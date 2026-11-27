package com.lab.modules.players.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lab.modules.players.entity.PlayerAccountEntity;
import com.lab.modules.players.dto.PlayerAccountDTO;
import com.lab.modules.players.params.PlayerPageParam;
import org.apache.ibatis.annotations.Param;

public interface PlayerAccountMapper extends BaseMapper<PlayerAccountEntity> {
    /** 返回符合条件的未删除玩家，分页插件生成相同条件的总数查询。 */
    IPage<PlayerAccountDTO> pageAccounts(Page<PlayerAccountDTO> page, @Param("filter") PlayerPageParam filter);
}
