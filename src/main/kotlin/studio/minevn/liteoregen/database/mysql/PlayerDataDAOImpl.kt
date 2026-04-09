package studio.minevn.liteoregen.database.mysql

import studio.minevn.liteoregen.database.PlayerDataDAO

class PlayerDataDAOImpl : PlayerDataDAO() {
    override fun insertDataScript() = """
        INSERT INTO `oregen_player_data` (`uuid`, `generator`)
        VALUES (?, ?)
    """.trimIndent()

    override fun isExistScript() = """
        SELECT `uuid` FROM `oregen_player_data` WHERE `uuid` = ?;
    """.trimIndent()

    override fun updateGeneratorScript() = """
        UPDATE `oregen_player_data` SET `generator` = ? WHERE `uuid` = ?;
    """.trimIndent()

    override fun getGeneratorScript() = """
        SELECT `generator` FROM `oregen_player_data` WHERE `uuid` = ?;
    """.trimIndent()
}
