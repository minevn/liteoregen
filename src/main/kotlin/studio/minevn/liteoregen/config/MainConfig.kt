package studio.minevn.liteoregen.config

import studio.minevn.liteoregen.severe
import studio.minevn.liteoregen.warning

class MainConfig : FileConfig("config") {
    val useFW: Boolean
    val useLW: Boolean
    val useSound = config.getBoolean("sound.enabled", true)
    val sound = config.getString("sound.name", "BLOCK_FIRE_EXTINGUISH")
    val soundVolume = config.getDouble("sound.volume", 1.0)
    val soundPitch = config.getDouble("sound.pitch", 1.0)
    val guiTitle = config.getString("gui.title", "&8Tỉ lệ quặng")
    val guiSize = config.getInt("gui.size", 27)
    val guiLore: MutableList<*>? = config.getList("gui.block.lore", listOf("&bTỉ lệ: &e%chance%%"))

    init {
        val configuredFW = config.getBoolean("mode.fenchWater", true)
        val configuredLW = config.getBoolean("mode.lavaWater", true)

        if (!configuredFW && !configuredLW) {
            severe("Cả hai mode fenchWater và lavaWater đều đang tắt. Plugin sẽ tự bật fenchWater để tránh cấu hình không hợp lệ.")
            warning("Đã mặc định bật mode fenchWater vì config không bật mode nào.")
            useFW = true
            useLW = false
        } else {
            useFW = configuredFW
            useLW = configuredLW
        }
    }
}
