package org.polyfrost.behindyou.test

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.polyfrost.behindyou.client.ConfigMigrator

class ConfigMigratorTest {
    private fun migrate(enabled: Boolean, speed: String, versions: String = ""): JsonObject {
        val config = JsonParser.parseString("""{"isEnabled": $enabled, "Animation": {"speed": $speed}$versions}""").asJsonObject
        ConfigMigrator.migrateConfig(config)
        return config
    }

    private fun notified(config: JsonObject) = config.get("NOTIFIED_SCHEMA_VERSION").asInt

    @Test
    fun `an enabled mod is turned off and the player hears about it`() {
        val config = migrate(enabled = true, speed = "1.0")

        assertEquals(false, config.get("isEnabled").asBoolean)
        assertEquals(0.4f, config.getAsJsonObject("Animation").get("speed").asFloat)
        assertEquals(0, notified(config))
    }

    @Test
    fun `a mod that was already off is not reported as turned off`() {
        assertEquals(1, notified(migrate(enabled = false, speed = "1.0")))
    }

    @Test
    fun `a reset animation time is reported`() {
        assertEquals(1, notified(migrate(enabled = true, speed = "1.0", SCHEMA_1)))
    }

    @Test
    fun `an animation time that was already the default is not reported as reset`() {
        assertEquals(2, notified(migrate(enabled = true, speed = "0.4", SCHEMA_1)))
    }

    @Test
    fun `nothing is reported when nothing changed`() {
        assertEquals(ConfigMigrator.CURRENT_SCHEMA_VERSION, notified(migrate(enabled = false, speed = "0.4")))
    }

    @Test
    fun `notices the player has not seen yet are kept`() {
        assertEquals(0, notified(migrate(enabled = false, speed = "1.0", """, "SCHEMA_VERSION": 1, "NOTIFIED_SCHEMA_VERSION": 0""")))
        assertEquals(1, notified(migrate(enabled = false, speed = "0.4", """, "SCHEMA_VERSION": 2, "NOTIFIED_SCHEMA_VERSION": 1""")))
    }

    private companion object {
        const val SCHEMA_1 = """, "SCHEMA_VERSION": 1, "NOTIFIED_SCHEMA_VERSION": 1"""
    }
}
