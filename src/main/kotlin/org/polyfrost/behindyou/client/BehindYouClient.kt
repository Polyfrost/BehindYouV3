package org.polyfrost.behindyou.client

import net.minecraft.client.CameraType
import net.minecraft.client.Minecraft
import org.polyfrost.oneconfig.api.event.v1.eventHandler
import org.polyfrost.oneconfig.api.event.v1.events.FramebufferRenderEvent
import org.polyfrost.oneconfig.api.event.v1.events.WorldEvent
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

object BehindYouClient {
    // blocks from target at which the eased out z animation counts as arrived for first person switching
    private const val ARRIVAL_EPSILON = 0.8f

    private const val VANILLA_DISTANCE = 4f

    private val minecraft: Minecraft
        get() = Minecraft.getInstance()

    private val fov: Float
        get() = minecraft.options.fov().get().toFloat()

    @get:JvmStatic var previousPerspective = CameraType.FIRST_PERSON
        private set

    private lateinit var zAnimation: Animation
    private lateinit var fovAnimation: Animation
    private var managedPerspective: CameraType? = null

    private var viewRefreshPending = false

    @get:JvmStatic var isFirstPersonPending = false
        private set

    private var lastLevel = 0f

    @JvmStatic val activePerspective: CameraType
        get() {
            if (isFirstPersonPending && minecraft.options.cameraType != previousPerspective) isFirstPersonPending = false
            return if (isFirstPersonPending) CameraType.FIRST_PERSON else minecraft.options.cameraType
        }

    @JvmStatic val isManagingPerspective: Boolean
        get() {
            val managed = managedPerspective ?: return false
            if (activePerspective != managed) {
                managedPerspective = null
                return false
            }

            if (managed == CameraType.FIRST_PERSON &&
                !isFirstPersonPending &&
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
            val finished = zAnimation.isFinished || abs(zAnimation.update() - zAnimation.to) <= ARRIVAL_EPSILON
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
        if (activePerspective != CameraType.FIRST_PERSON || !isFirstPersonPending) return
        if (BehindYouConfig.isEnabled && !isFinished) return

        isFirstPersonPending = false
        minecraft.options.setCameraType(CameraType.FIRST_PERSON)
    }

    @JvmStatic
    fun stopManagingPerspective(pendingTarget: CameraType = CameraType.FIRST_PERSON) {
        managedPerspective = null
        if (isFirstPersonPending) {
            isFirstPersonPending = false
            minecraft.options.setCameraType(pendingTarget)
        }
        if (viewRefreshPending) refreshView()
    }

    @JvmStatic
    fun cyclePerspective(next: CameraType): CameraType =
        if (isFirstPersonPending) CameraType.THIRD_PERSON_BACK else next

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
        if (isFirstPersonPending || minecraft.options.cameraType != CameraType.FIRST_PERSON) return zIn
        if (previousPerspective != CameraType.THIRD_PERSON_BACK) return zIn

        setupAnimations()
        return max(zIn, min(zAnimation.update(), lastLevel))
    }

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

        if (animate && currentPerspective != CameraType.FIRST_PERSON && perspective != CameraType.FIRST_PERSON) {
            zAnimation.to = 0.3f
            zAnimation.finishNow()
        }
        setTargetLevel(z, targetFov, animate)

        viewRefreshPending = animate && perspective == CameraType.FIRST_PERSON
        previousPerspective = minecraft.options.cameraType
        managedPerspective = perspective
        isFirstPersonPending = animate && perspective == CameraType.FIRST_PERSON
        if (!isFirstPersonPending) minecraft.options.setCameraType(perspective)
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
        if (::zAnimation.isInitialized && ::fovAnimation.isInitialized) return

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
        if (!::zAnimation.isInitialized || !::fovAnimation.isInitialized) return

        zAnimation = createAnimation(duration, zAnimation.value, zAnimation.to)
        zAnimation.finishNow()
        fovAnimation = createAnimation(duration, fovAnimation.value, fovAnimation.to)
        fovAnimation.finishNow()
    }
}
