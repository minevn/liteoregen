package studio.minevn.liteoregen.config

import net.minevn.libs.bukkit.FileConfig
import studio.minevn.liteoregen.LiteOreGen

open class FileConfig(fileName: String) : FileConfig(LiteOreGen.instance, fileName) {
    val main = LiteOreGen.instance
    override fun get(key: String) = super.get(key).replace("%PREFIX%", "&a[OreGen] ")
    override fun getList(key: String) = super.getList(key).map { it.replace("%PREFIX%", "&a[OreGen] ") }
}
