package com.lab.modules.settings;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.lab.modules.settings.dto.PlayerSettingsDTO;
import org.apache.ibatis.reflection.MetaObject;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PlayerSettingsMappingTest {
    /**
     * 保存后回读时，MyBatis-Plus 会按下划线列名写入四个属性。
     */
    @Test
    void mapsUncheckedSettingsAndCompletedOnboarding() {
        MybatisConfiguration config = new MybatisConfiguration();
        PlayerSettingsDTO settings = config.getObjectFactory().create(PlayerSettingsDTO.class);
        MetaObject row = config.newMetaObject(settings);
        for (String column : new String[]{"show_finger_hints", "skip_keyboard_prerequisite", "key_sound_enabled", "onboarding_completed"}) {
            row.setValue(row.findProperty(column, true), column.equals("onboarding_completed"));
        }
        assertEquals(false, settings.getShowFingerHints());
        assertEquals(false, settings.getSkipKeyboardPrerequisite());
        assertEquals(false, settings.getKeySoundEnabled());
        assertEquals(true, settings.getOnboardingCompleted());
    }
}
