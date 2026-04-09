package studio.minevn.liteoregen.generator

import net.minevn.libs.xseries.XMaterial
import org.bukkit.Material
import kotlin.random.Random

class Generator(
    var id: String,
    var name: String,
    var random: Map<String, Double>
) {
    private val weightedBlocks: List<Pair<Material, Int>>
    private val totalWeight: Int

    init {
        if (random.isEmpty()) {
            throw IllegalArgumentException("Generator $id không có block nào")
        }

        var runningWeight = 0
        val parsedBlocks = mutableListOf<Pair<Material, Int>>()

        random.forEach { (t, u) ->
            if (u < 0.0) {
                throw IllegalArgumentException("Tỉ lệ của $t không thể nhỏ hơn 0.0")
            } else if (u > 100.0) {
                throw IllegalArgumentException("Tỉ lệ của $t không thể lớn hơn 100.0")
            }

            val material = XMaterial.matchXMaterial(t).get().parseMaterial()
                ?: throw IllegalArgumentException("Block $t không hợp lệ")
            val weight = (u * 10).toInt()
            if (weight > 0) {
                runningWeight += weight
                parsedBlocks.add(material to runningWeight)
            }
        }

        weightedBlocks = parsedBlocks
        totalWeight = runningWeight
    }

    fun getGeneratedBlock(): Material {
        if (totalWeight <= 0) {
            return Material.COBBLESTONE
        }

        val rolledWeight = Random.nextInt(totalWeight) + 1
        for ((material, cumulativeWeight) in weightedBlocks) {
            if (rolledWeight <= cumulativeWeight) {
                return material
            }
        }

        return Material.COBBLESTONE
    }
}
