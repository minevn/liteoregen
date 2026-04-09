package studio.minevn.liteoregen.data

import org.bukkit.Bukkit
import studio.minevn.liteoregen.LiteOreGen
import studio.minevn.liteoregen.database.PlayerDataDAO
import studio.minevn.liteoregen.generator.Generator
import studio.minevn.liteoregen.info
import java.util.*
import java.util.concurrent.ConcurrentHashMap

class PlayerDataManager {
    private val main = LiteOreGen.instance
    private val playerData = ConcurrentHashMap<UUID, PlayerData>()

    fun loadPlayerData(uuid: UUID): PlayerData {
        val generator =
            PlayerDataDAO.getInstance().getGenerator(uuid, updateCache = false) ?: main.genConfig.getDefaultGenerator()
        val data = PlayerData(uuid, generator)
        playerData[uuid] = data
        info("Loaded player data for $uuid")
        return data
    }

    fun loadOrCreatePlayerData(uuid: UUID): PlayerData {
        val playerDataDAO = PlayerDataDAO.getInstance()
        if (!playerDataDAO.isExist(uuid)) {
            playerDataDAO.insertData(uuid, updateCache = false)
        }
        return loadPlayerData(uuid)
    }

    fun getPlayerData(uuid: UUID): PlayerData? {
        return playerData[uuid]
    }

    fun cacheGenerator(uuid: UUID, generator: Generator): PlayerData? {
        val cached = playerData[uuid] ?: return null
        cached.updateGen(generator)
        info("Updated cached player data for $uuid")
        return cached
    }

    fun refreshPlayerData(uuid: UUID): PlayerData? {
        if (!playerData.containsKey(uuid)) {
            return null
        }
        return loadPlayerData(uuid)
    }

    fun rebuildCache() {
        val onlinePlayers = Bukkit.getOnlinePlayers()
        playerData.clear()
        onlinePlayers.forEach { loadOrCreatePlayerData(it.uniqueId) }
        info("Rebuilt player cache for ${onlinePlayers.size} online players")
    }

    fun destroy(uuid: UUID, cause: DestroyCause) {
        playerData.remove(uuid)
        info("Destroyed player data for $uuid (${cause.name})")
    }
}

enum class DestroyCause {
    LEAVE,
    RELOAD
}
