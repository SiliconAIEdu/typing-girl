package com.lab.modules.settings.service;

import com.lab.modules.settings.dto.PlayerSettingsDTO;

public interface PlayerSettingsService {
    /**
     * 无记录时返回空，让旧设备有机会迁移其设置。
     */
    PlayerSettingsDTO load();

    /**
     * 初始化或主动修改后，返回实际生效的设置。
     */
    PlayerSettingsDTO save(PlayerSettingsDTO settings, boolean initialize);

    /**
     * 将朗读总开关保存到已认证的账号。
     */
    PlayerSettingsDTO setReadAloud(boolean enabled);

    /**
     * 跳过键位课程时保留该账号其余设置。
     */
    PlayerSettingsDTO skipKeyboard();
}
