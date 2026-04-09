package studio.minevn.liteoregen.commands

import net.minevn.libs.bukkit.command
import org.bukkit.entity.Player
import studio.minevn.liteoregen.LiteOreGen
import studio.minevn.liteoregen.gui.ChancesUI
import studio.minevn.liteoregen.runSync

class ChancesCmd {
    companion object {
        fun init() {
            command {
                description("Xem tỉ lệ quặng")

                action {
                    runSync {
                        val player = sender as? Player ?: return@runSync
                        ChancesUI(player).open()
                    }
                }

                register(LiteOreGen.instance, "chances")
            }
        }
    }
}
