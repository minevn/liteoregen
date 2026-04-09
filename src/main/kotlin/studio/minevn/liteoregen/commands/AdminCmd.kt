package studio.minevn.liteoregen.commands

import net.minevn.libs.bukkit.command
import org.bukkit.Bukkit
import studio.minevn.liteoregen.LiteOreGen
import studio.minevn.liteoregen.database.PlayerDataDAO
import studio.minevn.liteoregen.nameToUUID
import java.sql.SQLException

class AdminCmd {
    companion object {
        private val main = LiteOreGen.instance

        fun init() = command {
            addSubCommand(reload(), "reload")
            addSubCommand(setGen(), "setgen")
            addSubCommand(getGen(), "getgen")

            action {
                sender.sendMessage("§b§lCác lệnh của plugin LiteOreGen")
                sendSubCommandsUsage(sender, commandTree)
            }

            register(main, "liteoregen")
        }

        private fun reload() = command {
            description("Reload plugin")

            action {
                main.reload()
                sender.sendMessage("§aĐã reload plugin OreGen")
            }
        }

        // /liteoregen setgen CursedKiwi diamond
        private fun setGen() = command {
            description("Set gen cho người chơi")
            val usage = "<tên người chơi> <tên gen>"

            tabComplete {
                if (args.size == 1) {
                    return@tabComplete Bukkit.getOnlinePlayers().map { it.name }
                }

                if (args.size == 2) {
                    return@tabComplete main.genConfig.generators.map { it.id }
                }

                emptyList()
            }

            action {
                if (args.size < 2) {
                    sender.sendMessage("§cSử dụng: /liteoregen setgen $usage")
                    return@action
                }

                val uuid = nameToUUID(args[0])
                val genName = args[1]

                if (main.genConfig.getGen(genName) == null) {
                    sender.sendMessage("§cKhông tìm thấy gen $genName")
                    return@action
                }

                val playerDataDAO = PlayerDataDAO.getInstance()
                if (!playerDataDAO.isExist(uuid)) {
                    sender.sendMessage("§cNgười chơi ${args[0]} chưa có dữ liệu")
                    return@action
                }
                try {
                    playerDataDAO.updateGenerator(uuid, main.genConfig.getGen(genName)!!)
                    sender.sendMessage("§aĐã set gen $genName cho người chơi ${args[0]}")
                } catch (e: SQLException) {
                    sender.sendMessage("§cĐã xảy ra lỗi, hãy kiểm tra console")
                    e.printStackTrace()
                }
            }
        }

        // /liteoregen getgen CursedKiwi
        private fun getGen() = command {
            description("Lấy gen người chơi đang dùng")
            val usage = "<tên người chơi>"

            tabComplete {
                if (args.size == 1) {
                    return@tabComplete Bukkit.getOnlinePlayers().map { it.name }
                }

                emptyList()
            }

            action {
                if (args.isEmpty()) {
                    sender.sendMessage("§cSử dụng: /liteoregen getgen $usage")
                    return@action
                }

                val uuid = nameToUUID(args[0])

                val playerDataDAO = PlayerDataDAO.getInstance()
                if (!playerDataDAO.isExist(uuid)) {
                    sender.sendMessage("§cNgười chơi ${args[0]} chưa có dữ liệu")
                    return@action
                }

                try {
                    val gen = main.playerDataManager.getPlayerData(uuid)?.getGen()
                        ?: playerDataDAO.getGenerator(uuid)
                    if (gen == null) {
                        sender.sendMessage("§cNgười chơi ${args[0]} chưa có gen")
                    } else {
                        sender.sendMessage("§aGen của người chơi ${args[0]} là ${gen.name}")
                    }
                } catch (e: SQLException) {
                    sender.sendMessage("§cĐã xảy ra lỗi, hãy kiểm tra console")
                    e.printStackTrace()
                }
            }
        }
    }
}
