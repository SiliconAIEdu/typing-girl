-- NULL 区分尚未迁移的设备设置与玩家明确选择的开启、关闭。
ALTER TABLE typing_player_settings
    ADD COLUMN read_aloud_enabled BOOLEAN NULL;
