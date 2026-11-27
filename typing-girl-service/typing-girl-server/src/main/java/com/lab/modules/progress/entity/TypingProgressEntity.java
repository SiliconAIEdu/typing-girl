package com.lab.modules.progress.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.lab.base.entity.BaseEntity;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@TableName("typing_player_progress")
public class TypingProgressEntity extends BaseEntity {
    /**
     * 所属玩家，和账号主键一致。
     */
    @TableId(type = IdType.INPUT)
    private Long playerId;
    /**
     * 同一事务中保存的训练、星星和收藏。
     */
    private String snapshot;
}
