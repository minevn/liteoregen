package studio.minevn.liteoregen.hook

import me.clip.placeholderapi.expansion.PlaceholderExpansion
import org.bukkit.OfflinePlayer
import studio.minevn.liteoregen.LiteOreGen
import studio.minevn.liteoregen.database.PlayerDataDAO

class PapiHook : PlaceholderExpansion() {
    private val main = LiteOreGen.instance

    override fun getIdentifier(): String {
        return "liteoregen"
    }

    override fun getAuthor(): String {
        return main.description.authors[0]
    }

    override fun getVersion(): String {
        return main.description.version
    }

    override fun persist(): Boolean {
        return true
    }

    override fun onRequest(player: OfflinePlayer?, params: String): String? {
        val uuid = player?.uniqueId
        val playerDataDAO = PlayerDataDAO.getInstance()
        return when (params) {
            "id" -> uuid?.let {
                main.playerDataManager.getPlayerData(it)?.getGen()?.id
                    ?: playerDataDAO.getGenerator(it)?.id
            }

            "name" -> uuid?.let {
                main.playerDataManager.getPlayerData(it)?.getGen()?.name
                    ?: playerDataDAO.getGenerator(it)?.name
            }

            else -> null
        }
    }
}
