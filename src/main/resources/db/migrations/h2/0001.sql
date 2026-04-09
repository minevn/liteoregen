-- Tạo table: Config dạng EAV
CREATE TABLE "oregen_config"
(
    "key"   VARCHAR(64)  NOT NULL PRIMARY KEY,
    "value" VARCHAR(255) NOT NULL
);

-- Tạo table: Dữ liệu người chơi
CREATE TABLE "oregen_player_data"
(
    "uuid"      VARCHAR(64) NOT NULL PRIMARY KEY,
    "generator" VARCHAR(255)
);