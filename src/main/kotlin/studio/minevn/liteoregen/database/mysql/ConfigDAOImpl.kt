package studio.minevn.liteoregen.database.mysql

import studio.minevn.liteoregen.database.ConfigDAO

class ConfigDAOImpl : ConfigDAO() {
    override fun isTableExistsScript() = "SHOW TABLES LIKE 'oregen_config'"

    override fun getScript() = "SELECT * FROM oregen_config WHERE `key` = ?"

    override fun setScript() =
        "INSERT INTO oregen_config (`key`, `value`) VALUES (?, @value:=?) ON DUPLICATE KEY UPDATE `value` = @value"

    override fun deleteScript() = "DELETE FROM oregen_config WHERE `key` = ?"
}
