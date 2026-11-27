package com.lab.modules.players.service;

import com.lab.constant.LoginConstants;
import com.lab.modules.players.constant.PlayerAdminApi;
import com.lab.modules.players.entity.PlayerAccountEntity;
import com.lab.modules.players.mapper.PlayerAccountMapper;
import com.lab.modules.players.params.PlayerAccountParam;
import com.lab.modules.user.dto.SysSimpleUserDTO;
import com.lab.web.page.*;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.nio.charset.StandardCharsets;

@Service
@RequiredArgsConstructor
public class PlayerAccountService {
    private final PlayerAccountMapper playerAccountMapper;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    /** 按 ID 倒序返回公开账号字段与总数。 */
    public PageData<SysSimpleUserDTO> page(PageParam param) {
        IPage<SysSimpleUserDTO> records = playerAccountMapper.pageAccounts(new Page<>(param.getPage(), param.getLimit()));
        return new PageData<>(records.getRecords(), records.getTotal());
    }

    /** 注册玩家，账号唯一性由数据库保证。 */
    public void register(PlayerAccountParam param) {
        // 统一处理注册和更新的登录名。
        PlayerAccountEntity entity = account(param);
        // 仅持久化已校验的密码摘要。
        entity.setPasswordHash(hashPassword(param.password()));
        playerAccountMapper.insert(entity);
    }

    /** 按主键更新账号，未传密码时保留原摘要。 */
    public void update(long id, PlayerAccountParam param) {
        // 统一处理注册和更新的登录名。
        PlayerAccountEntity entity = account(param);
        entity.setId(id);
        if (param.password() != null) {
            entity.setPasswordHash(hashPassword(param.password()));
        }
        if (playerAccountMapper.updateById(entity) == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }

    /** 按登录名规范创建待持久化的账号资料。 */
    private PlayerAccountEntity account(PlayerAccountParam param) {
        PlayerAccountEntity entity = new PlayerAccountEntity();
        entity.setUsername(param.username().strip());
        return entity;
    }

    /** 按游戏登录规则限制 BCrypt 输入长度。 */
    private String hashPassword(String password) {
        if (password == null || password.isBlank() || password.length() < PlayerAdminApi.MIN_PASSWORD_LENGTH
                || password.getBytes(StandardCharsets.UTF_8).length > LoginConstants.BCRYPT_MAX_BYTES) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        return passwordEncoder.encode(password);
    }
}
