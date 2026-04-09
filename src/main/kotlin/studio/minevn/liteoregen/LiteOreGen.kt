package studio.minevn.liteoregen

import net.minevn.libs.bukkit.MineVNPlugin
import net.minevn.libs.bukkit.db.BukkitDBMigrator
import studio.minevn.liteoregen.commands.AdminCmd
import studio.minevn.liteoregen.commands.ChancesCmd
import studio.minevn.liteoregen.config.GenConfig
import studio.minevn.liteoregen.config.MainConfig
import studio.minevn.liteoregen.data.PlayerDataManager
import studio.minevn.liteoregen.database.ConfigDAO
import studio.minevn.liteoregen.hook.PapiHook
import studio.minevn.liteoregen.listener.BlockListener
import studio.minevn.liteoregen.listener.PlayerListener

@Suppress("unused")
class LiteOreGen : MineVNPlugin() {
    lateinit var config: MainConfig
    lateinit var genConfig: GenConfig
    lateinit var playerDataManager: PlayerDataManager

    @Suppress("DEPRECATION")
    override fun onEnable() {
        instance = this

        reload()
        playerDataManager = PlayerDataManager()
        //playerDataManager.rebuildCache()
        AdminCmd.init()
        ChancesCmd.init()
        PapiHook().register()

        listOf(
            BlockListener(),
            PlayerListener(),
        ).forEach {
            server.pluginManager.registerEvents(it, this)
        }
    }

    fun reload() {
        config = MainConfig()
        genConfig = GenConfig()
        initDatabase(config.config.getConfigurationSection("database")!!)
        migrate()
        if (::playerDataManager.isInitialized) {
            playerDataManager.rebuildCache()
        }
    }

    private fun migrate() {
        val configDao = ConfigDAO.getInstance()
        val currentVersion = (configDao.get("migration_version") ?: "0").toInt()
        val path = "db/migrations/${dbPool!!.getTypeName()}"
        val latestVersion = dbPool!!.getConnection().use {
            BukkitDBMigrator(this, it, path, currentVersion).migrate()
        }
        if (latestVersion > currentVersion) {
            configDao.set("migration_version", latestVersion.toString())
        }
    }

    companion object {
        lateinit var instance: LiteOreGen private set
    }
}
