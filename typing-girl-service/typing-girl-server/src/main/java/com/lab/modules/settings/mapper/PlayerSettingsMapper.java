package com.lab.modules.settings.mapper;

import com.lab.modules.settings.dto.PlayerSettingsDTO;
import org.apache.ibatis.annotations.*;

public interface PlayerSettingsMapper {
    /**
     * 按主键读取当前账号的设置。
     */
    @Select("SELECT show_finger_hints, skip_keyboard_prerequisite, key_sound_enabled, onboarding_completed, read_aloud_enabled FROM typing_player_settings WHERE player_id=#{id}")
    PlayerSettingsDTO load(long id);

    /**
     * 首次迁移只补缺失的偏好，防止旧设备覆盖云端选择。
     */
    @Insert("""
            <script>
            INSERT INTO typing_player_settings
                (player_id, show_finger_hints, skip_keyboard_prerequisite, key_sound_enabled, onboarding_completed, read_aloud_enabled, created_by, updated_by, created_at, updated_at)
            VALUES (#{id}, #{settings.showFingerHints}, #{settings.skipKeyboardPrerequisite}, #{settings.keySoundEnabled}, #{settings.onboardingCompleted}, #{settings.readAloudEnabled}, #{id}, #{id}, NOW(3), NOW(3))
            ON DUPLICATE KEY UPDATE
            <choose>
              <when test="initialize">read_aloud_enabled=COALESCE(read_aloud_enabled, VALUES(read_aloud_enabled))</when>
              <otherwise>
                show_finger_hints=VALUES(show_finger_hints), skip_keyboard_prerequisite=VALUES(skip_keyboard_prerequisite),
                key_sound_enabled=VALUES(key_sound_enabled), onboarding_completed=VALUES(onboarding_completed), read_aloud_enabled=COALESCE(VALUES(read_aloud_enabled), read_aloud_enabled), updated_by=VALUES(updated_by), updated_at=VALUES(updated_at)
              </otherwise>
            </choose>
            </script>
            """)
    void save(@Param("id") long id, @Param("settings") PlayerSettingsDTO settings, @Param("initialize") boolean initialize);

    /**
     * 朗读按钮只更新朗读偏好，保留其他设备最近的练习设置。
     */
    @Insert("INSERT INTO typing_player_settings (player_id, read_aloud_enabled, created_by, updated_by, created_at, updated_at) VALUES (#{id}, #{enabled}, #{id}, #{id}, NOW(3), NOW(3)) ON DUPLICATE KEY UPDATE read_aloud_enabled=VALUES(read_aloud_enabled), updated_at=NOW(3)")
    void setReadAloud(@Param("id") long id, @Param("enabled") boolean enabled);

    /**
     * 课程入口只修改键位前置选项。
     */
    @Insert("INSERT INTO typing_player_settings (player_id, skip_keyboard_prerequisite, created_by, updated_by, created_at, updated_at) VALUES (#{id}, TRUE, #{id}, #{id}, NOW(3), NOW(3)) ON DUPLICATE KEY UPDATE skip_keyboard_prerequisite=TRUE, updated_at=NOW(3)")
    void skipKeyboard(long id);
}
