package com.lab.modules.settings.service;

import com.lab.modules.settings.dto.PlayerSettingsDTO;
import com.lab.modules.settings.mapper.PlayerSettingsMapper;
import com.lab.util.UserUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PlayerSettingsService {
    private final PlayerSettingsMapper mapper;

    /** 无记录时返回空，让旧设备有机会迁移其设置。 */
    public PlayerSettingsDTO load() {
        return mapper.load(UserUtils.getCurrentUserId());
    }

    /** 初始化或主动修改后，返回实际生效的设置。 */
    @Transactional
    public PlayerSettingsDTO save(PlayerSettingsDTO settings, boolean initialize) {
        long id = UserUtils.getCurrentUserId();
        mapper.save(id, settings, initialize);
        return mapper.load(id);
    }

    /** 将朗读总开关保存到已认证的账号。 */
    @Transactional
    public PlayerSettingsDTO setReadAloud(boolean enabled) {
        long id = UserUtils.getCurrentUserId();
        mapper.setReadAloud(id, enabled);
        return mapper.load(id);
    }

    /** 跳过键位课程时保留该账号其余设置。 */
    @Transactional
    public PlayerSettingsDTO skipKeyboard() {
        long id = UserUtils.getCurrentUserId();
        mapper.skipKeyboard(id);
        return mapper.load(id);
    }
}
