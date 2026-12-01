package org.polyfrost.behindyou.client

import net.minecraft.client.CameraType
import net.minecraft.client.Minecraft
import org.polyfrost.oneconfig.api.event.v1.eventHandler
import org.polyfrost.oneconfig.api.event.v1.events.FramebufferRenderEvent
import org.polyfrost.oneconfig.api.event.v1.events.WorldEvent
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min

object BehindYouClient {
    // blocks from target at which the eased out z animation counts as arrived for first person switching
    private const val ARRIVAL_EPSILON = 0.8f

    private const val VANILLA_DISTANCE = 4f

    private const val HALF_TURN = 180f

    private val minecraft: Minecraft
        get() = Minecraft.getInstance()

    private val fov: Float
        get() = minecraft.options.fov().get().toFloat()

    @get:JvmStatic var previousPerspective = CameraType.FIRST_PERSON
        private set

    private lateinit var zAnimation: Animation
    private lateinit var fovAnimation: Animation

    private lateinit var orbitAnimation: Animation
    private var managedPerspective: CameraType? = null

    private var viewRefreshPending = false

    private var firstPersonPending = false

    private var lastLevel = 0f

    @JvmStatic val activePerspective: CameraType
        get() {
            if (firstPersonPending && minecraft.options.cameraType != previousPerspective) firstPersonPending = false
            return if (firstPersonPending) CameraType.FIRST_PERSON else minecraft.options.cameraType
        }

    @JvmStatic val isManagingPerspective: Boolean
        get() {
            val managed = managedPerspective ?: return false
            if (activePerspective != managed) {
                managedPerspective = null
                return false
            }

            if (managed == CameraType.FIRST_PERSON &&
                !firstPersonPending &&
                isFinished &&
                zAnimation.isFinished &&
                (!BehindYouConfig.Fov.enabled || fovAnimation.isFinished)
            ) {
                managedPerspective = null
                return false
            }

            return true
        }

    @JvmStatic val isFinished: Boolean
        get() {
            setupAnimations()
            val finished = zAnimation.isFinished || abs(zAnimation.value - zAnimation.to) <= ARRIVAL_EPSILON
            if (finished && viewRefreshPending) {
                refreshView(BehindYouConfig.Fov.enabled && !fovAnimation.isFinished && fovAnimation.value != fovAnimation.to)
            }
            return finished
        }

    private fun refreshView(stillPending: Boolean = false) {
        viewRefreshPending = stillPending
        //? if = 1.8.9
        //minecraft.worldRenderer.onViewChanged()
    }

    fun initialize() {
        ConfigMigrator.migrate()
        BehindYouConfig.preload()

        eventHandler<WorldEvent.Load> {
            ConfigMigrator.notifyPending()
        }

        eventHandler<FramebufferRenderEvent.End> {
            applyPendingFirstPerson()
        }
    }

    private fun applyPendingFirstPerson() {
        if (activePerspective != CameraType.FIRST_PERSON || !firstPersonPending) return
        if (BehindYouConfig.isEnabled && !isFinished) return

        firstPersonPending = false
        minecraft.options.setCameraType(CameraType.FIRST_PERSON)
    }

    fun stopManagingPerspective() {
        managedPerspective = null
        if (firstPersonPending) {
            firstPersonPending = false
            minecraft.options.setCameraType(CameraType.FIRST_PERSON)
        }
        if (viewRefreshPending) refreshView()
    }

    @JvmStatic
    fun cyclePerspective(next: CameraType): CameraType =
        if (firstPersonPending) CameraType.THIRD_PERSON_BACK else next

    @JvmStatic
    fun getLevel(zIn: Double): Double {
        if (!isManagingPerspective) return zIn

        setupAnimations()
        lastLevel = zAnimation.update().coerceAtMost(zIn.toFloat())
        return lastLevel.toDouble()
    }

    @JvmStatic
    fun getFirstPersonLevel(zIn: Float): Float {
        if (!BehindYouConfig.isEnabled || !isManagingPerspective) return zIn
        if (firstPersonPending || minecraft.options.cameraType != CameraType.FIRST_PERSON) return zIn

        setupAnimations()
        return max(zIn, min(zAnimation.update(), lastLevel))
    }

    @JvmStatic
    val orbitOffset: Float
        get() {
            if (!isManagingPerspective) return 0f

            setupAnimations()
            return orbitAnimation.update()
        }

    @JvmStatic
    fun getOrbitPitch(pitch: Float, offset: Float): Float =
        pitch * cos(Math.toRadians(offset.toDouble())).toFloat()

    @JvmStatic
    val isMirroredView: Boolean
        get() = minecraft.options.cameraType == CameraType.THIRD_PERSON_FRONT

    @JvmStatic
    fun getFov(fovIn: Float): Float {
        if (!BehindYouConfig.isEnabled || !BehindYouConfig.Fov.enabled || !isManagingPerspective) return fovIn

        setupAnimations()
        if (activePerspective == CameraType.FIRST_PERSON &&
            fovAnimation.isFinished &&
            fovAnimation.to != fovIn
        ) {
            fovAnimation.from = fovIn
            fovAnimation.to = fovIn
            fovAnimation.finishNow()
        }

        return fovAnimation.update()
    }

    @JvmStatic
    fun updatePerspective(perspective: CameraType) {
        val currentPerspective = activePerspective
        if (currentPerspective == perspective) return
        if (!isManagingPerspective) resetAnimationsToVanilla(currentPerspective)

        val (z, targetFov) = thirdPersonTargets(perspective) ?: (0f to fov)
        val animate = shouldAnimate(currentPerspective, perspective)

        val visiblePerspective = if (firstPersonPending) minecraft.options.cameraType else currentPerspective
        setTargetLevel(z, targetFov, animate)
        when {
            !animate || visiblePerspective == CameraType.FIRST_PERSON -> orbitAnimation.finishNow()
            perspective != CameraType.FIRST_PERSON && perspective != visiblePerspective -> startOrbit()
        }

        viewRefreshPending = animate && perspective == CameraType.FIRST_PERSON
        previousPerspective = minecraft.options.cameraType
        managedPerspective = perspective
        firstPersonPending = animate && perspective == CameraType.FIRST_PERSON
        if (!firstPersonPending) minecraft.options.setCameraType(perspective)
    }

    private fun startOrbit() {
        val shift = if (orbitAnimation.update() > 0f) -HALF_TURN else HALF_TURN
        orbitAnimation.retarget(0f, shift)
    }

    private fun shouldAnimate(from: CameraType, to: CameraType): Boolean {
        if (!BehindYouConfig.Animation.enabled) return false

        val isReturning = (to == CameraType.FIRST_PERSON)
        val mode = when (if (isReturning) from else to) {
            CameraType.THIRD_PERSON_FRONT -> BehindYouConfig.Animation.front
            CameraType.THIRD_PERSON_BACK -> BehindYouConfig.Animation.back
            else -> return false
        }

        return if (isReturning) mode.animateReturn else mode.animateEnter
    }

    private fun resetAnimationsToVanilla(perspective: CameraType) {
        setupAnimations()

        zAnimation.to = if (perspective == CameraType.FIRST_PERSON) 0f else VANILLA_DISTANCE
        zAnimation.finishNow()
        fovAnimation.to = fov
        fovAnimation.finishNow()
        orbitAnimation.finishNow()
    }

    private fun setTargetLevel(z: Float, fov: Float, animate: Boolean) {
        setupAnimations()

        if (animate) {
            zAnimation.retarget(z)
        } else {
            zAnimation.to = z
            zAnimation.finishNow()
        }

        if (!BehindYouConfig.Fov.enabled) return

        if (animate) {
            fovAnimation.retarget(fov)
        } else {
            fovAnimation.to = fov
            fovAnimation.finishNow()
        }
    }

    private fun setupAnimations() {
        if (::zAnimation.isInitialized && ::fovAnimation.isInitialized && ::orbitAnimation.isInitialized) return

        val targets = thirdPersonTargets(minecraft.options.cameraType)

        if (!::zAnimation.isInitialized) {
            val distance = targets?.first ?: 0f
            zAnimation = createAnimation(BehindYouConfig.Animation.speed.seconds, distance, distance)
            zAnimation.finishNow()
        }

        if (!::fovAnimation.isInitialized) {
            val targetFov = targets?.second ?: fov
            fovAnimation = createAnimation(BehindYouConfig.Animation.speed.seconds, targetFov, targetFov)
            fovAnimation.finishNow()
        }

        if (!::orbitAnimation.isInitialized) {
            orbitAnimation = createAnimation(BehindYouConfig.Animation.speed.seconds, 0f, 0f)
            orbitAnimation.finishNow()
        }
    }

    private fun thirdPersonTargets(perspective: CameraType): Pair<Float, Float>? = when (perspective) {
        CameraType.THIRD_PERSON_FRONT -> BehindYouConfig.Distance.front to BehindYouConfig.Fov.front
        CameraType.THIRD_PERSON_BACK -> BehindYouConfig.Distance.back to BehindYouConfig.Fov.back
        else -> null
    }

    private fun createAnimation(duration: Long, from: Float, to: Float): Animation =
        Animation(duration, from, to)

    fun syncActivePerspective(
        perspective: CameraType = activePerspective,
        distance: Float? = null,
        targetFov: Float? = null,
    ) {
        if (!isManagingPerspective || activePerspective != perspective) return
        val targets = thirdPersonTargets(perspective) ?: return

        setupAnimations()
        zAnimation.to = distance ?: targets.first
        zAnimation.finishNow()
        fovAnimation.to = targetFov ?: targets.second
        fovAnimation.finishNow()
    }

    fun modifyAnimations(duration: Long) {
        // animations that do not exist yet read the new duration from config in setupAnimations
        if (!::zAnimation.isInitialized || !::fovAnimation.isInitialized || !::orbitAnimation.isInitialized) return

        zAnimation = createAnimation(duration, zAnimation.value, zAnimation.to)
        zAnimation.finishNow()
        fovAnimation = createAnimation(duration, fovAnimation.value, fovAnimation.to)
        fovAnimation.finishNow()
        orbitAnimation = createAnimation(duration, orbitAnimation.value, orbitAnimation.to)
        orbitAnimation.finishNow()
    }
}
