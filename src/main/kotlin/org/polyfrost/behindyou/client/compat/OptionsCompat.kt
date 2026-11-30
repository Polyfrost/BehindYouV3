package org.polyfrost.behindyou.client.compat

//? if = 1.8.9 {
/*import java.util.function.Supplier
import kotlin.math.roundToInt
import net.minecraft.client.Minecraft
import net.minecraft.client.options.GameOptions

interface OptionsCompat {
    fun fov(): Supplier<Int> {
        return Supplier { self().fov.roundToInt() }
    }

    val cameraType: CameraType
        get() = CameraType.fromId(self().perspective)

    fun setCameraType(cameraType: CameraType) {
        self().perspective = cameraType.id

        val minecraft = Minecraft.getInstance()
        when (cameraType) {
            CameraType.FIRST_PERSON ->
                minecraft.gameRenderer.updateShader(minecraft.getCamera())
            CameraType.THIRD_PERSON_BACK ->
                minecraft.gameRenderer.updateShader(null)
            else ->
                {}
        }
        minecraft.worldRenderer.onViewChanged()
    }

    private fun self(): GameOptions {
        return (this as Any) as GameOptions
    }
}
*///?}
