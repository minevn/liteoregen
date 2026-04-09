package studio.minevn.liteoregen.database

import net.minevn.libs.db.DataAccess
import studio.minevn.liteoregen.LiteOreGen
import studio.minevn.liteoregen.generator.Generator
import java.util.*

abstract class PlayerDataDAO : DataAccess() {
    companion object {
        fun getInstance() = LiteOreGen.instance.getDAO(PlayerDataDAO::class)
    }

    private val main = LiteOreGen.instance

    abstract fun insertDataScript(): String
    abstract fun isExistScript(): String
    abstract fun updateGeneratorScript(): String
    abstract fun getGeneratorScript(): String

    fun insertData(uuid: UUID, updateCache: Boolean = true) {
        insertDataScript().statement {
            setString(1, uuid.toString())
            setString(2, "default")
            executeUpdate()
        }
        if (updateCache) {
            main.playerDataManager.refreshPlayerData(uuid)
        }
    }

    fun isExist(uuid: UUID) = isExistScript().statement {
        setString(1, uuid.toString())
        executeQuery().use {
            it.next()
        }
    }

    fun updateGenerator(uuid: UUID, generator: Generator, updateCache: Boolean = true) = run {
        updateGeneratorScript().statement {
            setString(1, generator.id)
            setString(2, uuid.toString())
            executeUpdate()
        }
        if (updateCache) {
            main.playerDataManager.cacheGenerator(uuid, generator)
        }
    }

    fun getGenerator(uuid: UUID, updateCache: Boolean = true) = getGeneratorScript().statement {
        setString(1, uuid.toString())
        executeQuery().use {
            val generator = if (it.next()) main.genConfig.getGen(it.getString("generator")) else null
            if (updateCache && generator != null) {
                main.playerDataManager.cacheGenerator(uuid, generator)
            }
            generator
        }
    }
}
