plugins {
    id("dev.kikugie.stonecutter")
    id("org.polyfrost.mod.root")
}

stonecutter active "26.4-fabric" /* [SC] DO NOT EDIT */

stonecutter parameters {
    replacements {
        string(eval(current.version, "= 1.8.9")) {
            replace(
                "net.minecraft.client.CameraType",
                "org.polyfrost.behindyou.client.compat.CameraType",
            )
        }
    }
}
