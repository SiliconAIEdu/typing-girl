package com.lab.modules.settings.service.impl;

import com.lab.modules.settings.service.PlayerSettingsService;

import com.lab.modules.settings.dto.PlayerSettingsDTO;
import com.lab.modules.settings.mapper.PlayerSettingsMapper;
import com.lab.util.UserUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PlayerSettingsServiceImpl implements PlayerSettingsService {
    private final PlayerSettingsMapper playerSettingsMapper;

    /**
     * 无记录时返回空，让旧设备有机会迁移其设置。
     */
    @Override
    public PlayerSettingsDTO load() {
        return playerSettingsMapper.load(UserUtils.getCurrentUserId());
    }

    /**
     * 初始化或主动修改后，返回实际生效的设置。
     */
    @Override
    @Transactional
    public PlayerSettingsDTO save(PlayerSettingsDTO settings, boolean initialize) {
        long id = UserUtils.getCurrentUserId();
        playerSettingsMapper.save(id, settings, initialize);
        return playerSettingsMapper.load(id);
    }

    /**
     * 将朗读总开关保存到已认证的账号。
     */
    @Override
    @Transactional
    public PlayerSettingsDTO setReadAloud(boolean enabled) {
        long id = UserUtils.getCurrentUserId();
        playerSettingsMapper.setReadAloud(id, enabled);
        return playerSettingsMapper.load(id);
    }

    /**
     * 跳过键位课程时保留该账号其余设置。
     */
    @Override
    @Transactional
    public PlayerSettingsDTO skipKeyboard() {
        long id = UserUtils.getCurrentUserId();
        playerSettingsMapper.skipKeyboard(id);
        return playerSettingsMapper.load(id);
    }
}
