package studio.minevn.liteoregen.database.h2

import studio.minevn.liteoregen.database.PlayerDataDAO

class PlayerDataDAOImpl : PlayerDataDAO() {
    override fun insertDataScript() = """
        MERGE INTO "oregen_player_data" AS target
        USING (
            VALUES (?, ?)
        ) AS source ("uuid", "generator")
        ON target."uuid" = source."uuid"
        WHEN MATCHED THEN
            UPDATE SET
                target."generator" = source."generator"
        WHEN NOT MATCHED THEN
            INSERT ("uuid", "generator")
            VALUES (source."uuid", source."generator");
    """.trimIndent()

    override fun isExistScript() = """
        SELECT "uuid" FROM "oregen_player_data" WHERE "uuid" = ?;
    """.trimIndent()

    override fun updateGeneratorScript() = """
        UPDATE "oregen_player_data" SET "generator" = ? WHERE "uuid" = ?;
    """.trimIndent()

    override fun getGeneratorScript() = """
        SELECT "generator" FROM "oregen_player_data" WHERE "uuid" = ?;
    """.trimIndent()
}
