package com.lab.base.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 共享审计字段；主键由具体实体映射。
 */
@Getter
@Setter
public abstract class BaseEntity implements Serializable {
    /**
     * 首次写入时的玩家 ID，系统任务允许为空。
     */
    @TableField(fill = FieldFill.INSERT, updateStrategy = FieldStrategy.NEVER)
    private Long createdBy;

    /**
     * 首次写入时间，对应既有 created_at 列。
     */
    @TableField(value = "created_at", fill = FieldFill.INSERT, updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime createdTime;

    /**
     * 最近执行写入的玩家 ID。
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Long updatedBy;

    /**
     * 最近写入时间，对应既有 updated_at 列。
     */
    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;
}
