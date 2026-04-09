package studio.minevn.liteoregen.listener

import net.minevn.libs.xseries.XBlock
import org.bukkit.Material
import org.bukkit.block.Block
import org.bukkit.block.BlockFace
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.block.BlockBreakEvent
import org.bukkit.event.block.BlockFromToEvent
import studio.minevn.liteoregen.*
import java.util.*


class BlockListener : Listener {
    private val main = LiteOreGen.instance
    private val playerDataManager = main.playerDataManager

    private fun canGenerateLW(material: Material, b: Block): Boolean {
        val isWater = XBlock.isWater(material)
        for (face in FACES) {
            val type: Material = b.getRelative(face).type
            if ((isWater && XBlock.isLava(type) || !isWater && XBlock.isWater(type))) {
                return true
            }
        }

        return false
    }

    private fun canGenerateFW(material: Material, b: Block): Boolean {
        val isWater = XBlock.isWater(material)
        for (face in FACES) {
            val type = b.getRelative(face)
            if (isFench(type) && isWater) {
                return true
            }
        }

        return false
    }

    private fun isResultOfLavaWaterInteraction(brokenBlock: Block): Boolean {
        var hasAdjacentLava = false
        var hasAdjacentWater = false

        for (face in FACES) {
            val adjacentBlockType = brokenBlock.getRelative(face).type

            if (XBlock.isLava(adjacentBlockType)) {
                hasAdjacentLava = true
            } else if (XBlock.isWater(adjacentBlockType)) {
                hasAdjacentWater = true
            }

            if (hasAdjacentLava && hasAdjacentWater) {
                return true
            }
        }

        return false
    }

    private fun isResultOfFenceWaterInteraction(brokenBlock: Block): Boolean {
        var hasAdjacentFence = false
        var hasAdjacentWater = false

        for (face in FACES) {
            val adjacentBlock = brokenBlock.getRelative(face)

            if (isFench(adjacentBlock)) {
                hasAdjacentFence = true
            } else if (XBlock.isWater(adjacentBlock.type)) {
                hasAdjacentWater = true
            }

            if (hasAdjacentFence && hasAdjacentWater) {
                return true
            }
        }

        return false
    }

    private fun generateCB(b: Block) {
        b.type = Material.COBBLESTONE
    }

    private fun placeBlock(block: Block, uuid: UUID) {
        val generator = playerDataManager.getPlayerData(uuid)?.getGen() ?: main.genConfig.getDefaultGenerator()
        val generatedBlock = generator.getGeneratedBlock()
        block.type = generatedBlock
        if (main.config.useSound) {
            val player = playerFromUUID(uuid)
            if (player != null) {
                main.config.sound?.let {
                    playSound(
                        player, it,
                        main.config.soundVolume.toFloat(),
                        main.config.soundPitch.toFloat()
                    )
                }
            }
        }
    }

    @EventHandler
    fun onOre(e: BlockFromToEvent) {
        val source = e.block
        val to = e.toBlock
        val sourceMat = source.type
        val toMat = to.type
        val face = e.face

        if (XBlock.isAir(sourceMat)) {
            return
        }
        if (XBlock.isWater(sourceMat) || XBlock.isLava(sourceMat)) {
            if ((XBlock.isAir(toMat) || XBlock.isWater(toMat))
                && XBlock.isWaterStationary(source)
                && canGenerateLW(sourceMat, to)
                && face != BlockFace.DOWN
            ) {
                if (XBlock.isLava(sourceMat) && !isSurroundedByWater(to.location)) {
                    return
                }
                e.isCancelled = true
                generateCB(to)
            } else if (canGenerateFW(sourceMat, to)) {
                e.isCancelled = true
                generateCB(to)
            }
        }
    }

    @EventHandler
    fun onBreak(e: BlockBreakEvent) {
        val block = e.block
        val uuid = e.player.uniqueId
        if (isResultOfLavaWaterInteraction(block)) {
            if (main.config.useLW) {
                runSync { placeBlock(block, uuid) }
                return
            } else {
                runSync { generateCB(block) }
            }
        }

        if (isResultOfFenceWaterInteraction(block)) {
            if (main.config.useFW) {
                runSync { placeBlock(block, uuid) }
                return
            } else {
                runSync { generateCB(block) }
            }
        }
    }
}
