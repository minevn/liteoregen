package studio.minevn.liteoregen.listener

import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.event.player.PlayerQuitEvent
import studio.minevn.liteoregen.LiteOreGen
import studio.minevn.liteoregen.data.DestroyCause

class PlayerListener : Listener {
    private val main = LiteOreGen.instance
    private val playerDataManager = main.playerDataManager

    @EventHandler
    fun onJoin(event: PlayerJoinEvent) {
        playerDataManager.loadOrCreatePlayerData(event.player.uniqueId)
    }

    @EventHandler
    fun onQuit(event: PlayerQuitEvent) {
        val uuid = event.player.uniqueId
        playerDataManager.destroy(uuid, DestroyCause.LEAVE)
    }
}
