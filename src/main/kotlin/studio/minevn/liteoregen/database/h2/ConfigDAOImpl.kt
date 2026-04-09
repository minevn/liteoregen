package studio.minevn.liteoregen.database.h2

import studio.minevn.liteoregen.database.ConfigDAO

class ConfigDAOImpl : ConfigDAO() {

    override fun isTableExistsScript() =
        "SELECT * FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_NAME = 'oregen_config' and TABLE_SCHEMA = 'PUBLIC'"

    override fun getScript() = """SELECT * FROM "oregen_config" WHERE "key" = ?"""

    override fun setScript() = """MERGE INTO "oregen_config"("key", "value") KEY("key") VALUES (?, ?)"""

    override fun deleteScript() = """DELETE FROM "oregen_config" WHERE "key" = ?"""
}
