-- 原游戏停止写入后执行一次，保留玩家 ID；账号由平台独立管理。
CREATE DATABASE typing_girl CHARACTER SET utf8mb4;
CREATE TABLE typing_girl.typing_player_progress LIKE kick_key.typing_player_progress;
CREATE TABLE typing_girl.typing_player_settings LIKE kick_key.typing_player_settings;
CREATE TABLE typing_girl.typing_practice_run LIKE kick_key.typing_practice_run;
ALTER TABLE typing_girl.typing_practice_run ADD FOREIGN KEY (player_id) REFERENCES typing_girl.typing_player_progress(player_id);

START TRANSACTION;
INSERT INTO typing_girl.typing_player_progress SELECT * FROM kick_key.typing_player_progress;
INSERT INTO typing_girl.typing_player_settings SELECT * FROM kick_key.typing_player_settings;
INSERT INTO typing_girl.typing_practice_run SELECT * FROM kick_key.typing_practice_run;
COMMIT;
