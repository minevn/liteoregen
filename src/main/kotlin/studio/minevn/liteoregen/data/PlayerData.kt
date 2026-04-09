package studio.minevn.liteoregen.data

import studio.minevn.liteoregen.generator.Generator
import java.util.*

class PlayerData(val uuid: UUID, private var gen: Generator) {
    fun getGen(): Generator {
        return gen
    }

    fun updateGen(gen: Generator) {
        this.gen = gen
    }
}
