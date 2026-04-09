@file:Suppress("DEPRECATION")

package studio.minevn.liteoregen.gui

import net.minevn.libs.xseries.XMaterial
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.HandlerList
import org.bukkit.event.Listener
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.InventoryCloseEvent
import org.bukkit.event.inventory.InventoryDragEvent
import org.bukkit.inventory.Inventory
import org.bukkit.inventory.ItemStack
import studio.minevn.liteoregen.LiteOreGen
import studio.minevn.liteoregen.color
import java.util.*


class ChancesUI(private val viewer: Player) : Listener {
    private val main = LiteOreGen.instance
    private val config = main.config
    private val genConfig = main.genConfig
    private val playerDataManager = main.playerDataManager
    private var inventory: Inventory? = null
    private val contents: LinkedHashMap<Material, Double> = LinkedHashMap()

    init {
        inventory = config.guiTitle?.let {
            main.server.createInventory(null, config.guiSize, it.color())
        }
        main.server.pluginManager.registerEvents(this, main)
    }

    private fun build() {
        if (inventory == null) return
        inventory!!.clear()
        contents.clear()

        val generator = viewer.uniqueId.let {
            playerDataManager.getPlayerData(it)?.getGen()?.id ?: "default"
        }

        genConfig.getGen(generator)?.random?.forEach { (t, u) ->
            val item = XMaterial.matchXMaterial(t).get().parseMaterial()
            if (item != null) {
                contents[item] = u
            }
        }

        contents.forEach { (t, u) ->
            val item = ItemStack(t)
            val meta = item.itemMeta
            // meta?.setDisplayName(t.name)
            val lore = LinkedList<String>()
            config.guiLore?.forEach {
                lore.add(
                    it
                        .toString()
                        .replace("%chance%", u.toString())
                        .color()
                )
            }
            meta?.lore = lore
            item.itemMeta = meta
            inventory?.addItem(item)
        }
    }

    fun open() {
        build()
        viewer.openInventory(inventory!!)
    }

    @EventHandler
    fun onInventoryDrag(e: InventoryDragEvent) {
        if (e.view.topInventory == inventory) e.isCancelled = true
    }

    @EventHandler
    fun onClick(e: InventoryClickEvent) {
        if (e.view.topInventory == inventory) e.isCancelled = true
    }

    @EventHandler
    fun onClose(e: InventoryCloseEvent) {
        if (e.inventory == inventory) {
            HandlerList.unregisterAll(this)
        }
    }
}
