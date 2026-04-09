@file:Suppress("DEPRECATION", "UNUSED")

package studio.minevn.liteoregen

import net.md_5.bungee.api.ChatColor
import net.minevn.libs.xseries.XBlock
import net.minevn.libs.xseries.XMaterial
import net.minevn.libs.xseries.XSound
import org.bukkit.Bukkit
import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.Sound
import org.bukkit.block.Block
import org.bukkit.block.BlockFace
import org.bukkit.entity.Player
import java.util.*
import java.util.concurrent.ForkJoinPool
import java.util.logging.Level


private val main = LiteOreGen.instance

fun info(message: String) = main.logger.info(message)
fun warning(message: String) = main.logger.warning(message)
fun severe(message: String) = main.logger.severe(message)
fun String?.color(): String = ChatColor.translateAlternateColorCodes('&', this)
fun Exception.warning(message: String) = main.logger.log(Level.WARNING, message, this)
fun Exception.severe(message: String) = main.logger.log(Level.SEVERE, message, this)
fun List<String>?.color() = this?.map { it.color() }
fun runAsync(task: Runnable) = ForkJoinPool.commonPool().execute(task)
fun runSync(task: Runnable) = main.server.scheduler.runTask(main, task)

fun printColor(message: String) {
    Bukkit.getConsoleSender()
        .sendMessage("\u001b[1;30m[\u001b[1;33m" + main.name + "\u001b[1;30m]\u001b[0m " + message)
}

fun parseMaterial(material: String): Material? {
    return try {
        XMaterial.matchXMaterial(material).get().parseMaterial()
    } catch (e: IllegalArgumentException) {
        e.warning("Material $material is not exists, parsing to AIR")
        Material.AIR
    }
}

fun parseSound(sound: String): Sound? {
    try {
        return XSound.matchXSound(sound).get().parseSound()
    } catch (e: IllegalArgumentException) {
        e.warning("Sound $sound is not exists")
        return null
    }
}

fun playSound(player: Player, sound: String, volume: Float, pitch: Float) {
    val s = parseSound(sound) ?: return
    player.playSound(player.location, s, volume, pitch)

}

fun uuidToName(uuid: UUID): String {
    return main.server.getOfflinePlayer(uuid).name ?: "Unknown"
}

fun nameToUUID(name: String): UUID {
    return main.server.getOfflinePlayer(name).uniqueId
}

fun playerFromUUID(uuid: UUID): Player? {
    return main.server.getPlayer(uuid)
}

val FACES = arrayOf(
    BlockFace.SELF,
    BlockFace.UP,
    BlockFace.DOWN,
    BlockFace.NORTH,
    BlockFace.EAST,
    BlockFace.SOUTH,
    BlockFace.WEST
)

fun isSurroundedByWater(loc: Location): Boolean {
    val world = loc.world
    val x = loc.blockX
    val y = loc.blockY
    val z = loc.blockZ
    return XBlock.isWater(world.getBlockAt(x + 1, y, z).type) ||
            XBlock.isWater(world.getBlockAt(x - 1, y, z).type) ||
            XBlock.isWater(world.getBlockAt(x, y, z + 1).type) ||
            XBlock.isWater(world.getBlockAt(x, y, z - 1).type)
}

fun isFench(block: Block): Boolean {
    return block.type.name.contains("FENCE")
}
