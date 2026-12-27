package org.polyfrost.behindyou.client

import net.minecraft.client.CameraType
import org.polyfrost.behindyou.BehindYouConstants
import org.polyfrost.oneconfig.api.config.v1.Config
import org.polyfrost.oneconfig.api.config.v1.annotations.Accordion
import org.polyfrost.oneconfig.api.config.v1.annotations.Dropdown
import org.polyfrost.oneconfig.api.config.v1.annotations.Include
import org.polyfrost.oneconfig.api.config.v1.annotations.Keybind
import org.polyfrost.oneconfig.api.config.v1.annotations.RadioButton
import org.polyfrost.oneconfig.api.config.v1.annotations.Slider
import org.polyfrost.oneconfig.api.config.v1.annotations.Switch
import org.polyfrost.oneconfig.api.ui.v1.keybind.KeybindHelper
import org.polyfrost.oneconfig.api.ui.v1.keybind.KeybindManager

object BehindYouConfig : Config(
    BehindYouConstants.CONFIG_ID,
    "/assets/behindyouv3/behindyou_dark.svg",
    BehindYouConstants.DISPLAY_NAME,
    Category.QOL
) {
    /** schema this config was written against and is maintained by [ConfigMigrator] */
    @Include
    var SCHEMA_VERSION = ConfigMigrator.CURRENT_SCHEMA_VERSION

    /** newest schema whose migration the player has been told about */
    @Include
    var NOTIFIED_SCHEMA_VERSION = ConfigMigrator.CURRENT_SCHEMA_VERSION

    @Switch(title = "behindyouv3.config.enabled", description = "behindyouv3.config.enabled.description")
    var isEnabled = false

    @Accordion(title = "behindyouv3.config.keybinds", subcategory = "behindyouv3.config.subcategory.keybind_settings", index = 0)
    object Keybinds {
        @Keybind(title = "behindyouv3.config.keybinds.back_keybind")
        var backKeybind = KeybindHelper.builder().action { isDown ->
            if (!isEnabled || backKeybindHandleMode == KeybindHandleMode.Toggle && !isDown) return@action false

            val perspective = when {
                backKeybindHandleMode == KeybindHandleMode.Hold && !isDown -> CameraType.FIRST_PERSON
                BehindYouClient.activePerspective == CameraType.THIRD_PERSON_BACK -> CameraType.FIRST_PERSON
                else -> CameraType.THIRD_PERSON_BACK
            }
            BehindYouClient.updatePerspective(perspective)
            true
        }.build()

        @RadioButton(title = "behindyouv3.config.keybinds.back_keybind_mode", description = "behindyouv3.config.keybinds.back_keybind_mode.description", options = ["behindyouv3.config.keybind_mode.option.hold", "behindyouv3.config.keybind_mode.option.toggle"])
        var backKeybindHandleMode = KeybindHandleMode.Hold

        @Keybind(title = "behindyouv3.config.keybinds.front_keybind")
        var frontKeybind = KeybindHelper.builder().action { isDown ->
            if (!isEnabled || frontKeybindHandleMode == KeybindHandleMode.Toggle && !isDown) return@action false

            val perspective = when {
                frontKeybindHandleMode == KeybindHandleMode.Hold && !isDown -> CameraType.FIRST_PERSON
                BehindYouClient.activePerspective == CameraType.THIRD_PERSON_FRONT -> CameraType.FIRST_PERSON
                else -> CameraType.THIRD_PERSON_FRONT
            }
            BehindYouClient.updatePerspective(perspective)
            true
        }.build()

        @RadioButton(title = "behindyouv3.config.keybinds.front_keybind_mode", description = "behindyouv3.config.keybinds.front_keybind_mode.description", options = ["behindyouv3.config.keybind_mode.option.hold", "behindyouv3.config.keybind_mode.option.toggle"])
        var frontKeybindHandleMode = KeybindHandleMode.Hold

        @Switch(title = "behindyouv3.config.keybinds.enable_f5", description = "behindyouv3.config.keybinds.enable_f5.description")
        var enableF5 = false
    }

    @Accordion(title = "behindyouv3.config.animation", description = "behindyouv3.config.animation.description", subcategory = "behindyouv3.config.subcategory.camera_settings", index = 1)
    object Animation {
        @Include
        var enabled = true

        @Slider(title = "behindyouv3.config.animation.speed", min = 0.1f, max = 2f, step = 0.1f)
        var speed = 0.4f

        @Dropdown(title = "behindyouv3.config.animation.back", options = ["behindyouv3.config.animation.option.never", "behindyouv3.config.animation.option.entering_back_view", "behindyouv3.config.animation.option.returning_to_first_person", "behindyouv3.config.animation.option.always"])
        var back = AnimationMode.Both

        @Dropdown(title = "behindyouv3.config.animation.front", options = ["behindyouv3.config.animation.option.never", "behindyouv3.config.animation.option.entering_front_view", "behindyouv3.config.animation.option.returning_to_first_person", "behindyouv3.config.animation.option.always"])
        var front = AnimationMode.Both
    }

    @Accordion(title = "behindyouv3.config.fov", description = "behindyouv3.config.fov.description", subcategory = "behindyouv3.config.subcategory.camera_settings", index = 2)
    object Fov {
        @Include
        var enabled = true

        @Slider(title = "behindyouv3.config.fov.back", min = 30F, max = 110F)
        var back = 90f

        @Slider(title = "behindyouv3.config.fov.front", min = 30F, max = 110F)
        var front = 90f
    }

    @Accordion(title = "behindyouv3.config.distance", description = "behindyouv3.config.distance.description", subcategory = "behindyouv3.config.subcategory.camera_settings", index = 3)
    object Distance {
        @Slider(title = "behindyouv3.config.distance.back", min = 1f, max = 4f, step = 0.1f)
        var back = 4f

        @Slider(title = "behindyouv3.config.distance.front", min = 1f, max = 4f, step = 0.1f)
        var front = 4f
    }

    init {
        addAliases(*arrayOf(BehindYouConstants.ALIAS, "Snap Look"))
        getProperty("isEnabled").addMetadata("searchTags", listOf(BehindYouConstants.ALIAS, "Snap Look"))

        addCallback("isEnabled") { value: Boolean ->
            if (!value) BehindYouClient.stopManagingPerspective()
            false
        }

        // OneConfig cannot hide accordions themselves, so hide each option within them instead.
        for (option in arrayOf(
            "Keybinds.backKeybind",
            "Keybinds.backKeybindHandleMode",
            "Keybinds.frontKeybind",
            "Keybinds.frontKeybindHandleMode",
            "Keybinds.enableF5",
            "Animation.enabled",
            "Animation.speed",
            "Animation.back",
            "Animation.front",
            "Fov.enabled",
            "Fov.back",
            "Fov.front",
            "Distance.back",
            "Distance.front",
        )) {
            hideIf(option, "isEnabled")
        }

        addDependency("Animation.speed", "Animation.enabled")
        addDependency("Animation.back", "Animation.enabled")
        addDependency("Animation.front", "Animation.enabled")
        addCallback("Animation.speed") { value: Float ->
            BehindYouClient.modifyAnimations(value.seconds)
            false
        }

        addDependency("Fov.back", "Fov.enabled")
        addDependency("Fov.front", "Fov.enabled")
        addCallback("Fov.enabled") { value: Boolean ->
            if (value) BehindYouClient.syncActivePerspective()
            false
        }
        addCallback("Fov.back") { value: Float ->
            BehindYouClient.syncActivePerspective(CameraType.THIRD_PERSON_BACK, targetFov = value)
            false
        }
        addCallback("Fov.front") { value: Float ->
            BehindYouClient.syncActivePerspective(CameraType.THIRD_PERSON_FRONT, targetFov = value)
            false
        }
        addCallback("Distance.back") { value: Float ->
            BehindYouClient.syncActivePerspective(CameraType.THIRD_PERSON_BACK, distance = value)
            false
        }
        addCallback("Distance.front") { value: Float ->
            BehindYouClient.syncActivePerspective(CameraType.THIRD_PERSON_FRONT, distance = value)
            false
        }

        KeybindManager.register(Keybinds.backKeybind)
        KeybindManager.register(Keybinds.frontKeybind)
    }
}
