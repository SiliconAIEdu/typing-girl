package com.lab.modules.players.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lab.modules.players.entity.PlayerAccountEntity;
import com.lab.modules.user.dto.SysSimpleUserDTO;
import org.apache.ibatis.annotations.Select;

public interface PlayerAccountMapper extends BaseMapper<PlayerAccountEntity> {
    @Select("SELECT id, username FROM player_account ORDER BY id DESC")
    IPage<SysSimpleUserDTO> pageAccounts(Page<SysSimpleUserDTO> page);
}
