package studio.minevn.liteoregen.config

import studio.minevn.liteoregen.color
import studio.minevn.liteoregen.generator.Generator
import studio.minevn.liteoregen.printColor
import studio.minevn.liteoregen.warning
import java.util.*


class GenConfig : FileConfig("generator") {
    val generators = LinkedList<Generator>()

    init {
        loadGenerators()
    }

    private fun loadGenerators() {
        var count = 0
        config.getKeys(false).forEach { id ->
            try {
                config.getConfigurationSection(id)?.let { generatorSection ->
                    val name = generatorSection.getString("name").color()
                    val random = generatorSection.getStringList("random").associate {
                        val (key, value) = it.split(":")
                        key to value.toDouble()
                    }
                    generators.add(Generator(id, name, random))
                    printColor("&aĐã load generator &e$id".color())
                    count++
                }
            } catch (e: Exception) {
                e.warning("Có lỗi xảy ra khi load generator $id, hãy kiểm tra config")
                e.printStackTrace()
            }
        }
        printColor("&aĐã load &e$count &agenerators".color())
    }

    fun getGen(id: String): Generator? {
        return generators.find { it.id == id }
    }

    fun getDefaultGenerator(): Generator {
        return getGen("default")!!
    }
}
