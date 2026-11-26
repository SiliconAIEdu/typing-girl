package com.lab.config;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.lab.base.entity.BaseEntity;
import com.lab.util.UserUtils;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class MybatisPlusMetaObjHandler implements MetaObjectHandler {
    /**
     * 新增实体时补齐时间及可识别的操作者，保留已有审计值。
     */
    @Override
    public void insertFill(MetaObject metaObject) {
        if (!(metaObject.getOriginalObject() instanceof BaseEntity entity)) {
            return;
        }
        LocalDateTime now = LocalDateTime.now();
        if (entity.getCreatedTime() == null) {
            entity.setCreatedTime(now);
        }
        if (entity.getUpdatedTime() == null) {
            entity.setUpdatedTime(now);
        }
        Long userId = UserUtils.getCurrentUserIdOrNull();
        if (entity.getCreatedBy() == null) {
            entity.setCreatedBy(userId);
        }
        if (entity.getUpdatedBy() == null) {
            entity.setUpdatedBy(userId);
        }
    }

    /**
     * 更新实体时刷新时间；仅在存在登录玩家时覆盖更新人。
     */
    @Override
    public void updateFill(MetaObject metaObject) {
        if (!(metaObject.getOriginalObject() instanceof BaseEntity entity)) {
            return;
        }
        entity.setUpdatedTime(LocalDateTime.now());
        Long userId = UserUtils.getCurrentUserIdOrNull();
        if (userId != null) {
            entity.setUpdatedBy(userId);
        }
    }
}
