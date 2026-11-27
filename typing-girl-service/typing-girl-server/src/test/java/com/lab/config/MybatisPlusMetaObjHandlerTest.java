package com.lab.config;

import com.lab.base.entity.BaseEntity;
import com.lab.constant.LoginConstants;
import org.apache.ibatis.reflection.MetaObject;
import org.apache.ibatis.reflection.SystemMetaObject;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class MybatisPlusMetaObjHandlerTest {
    /**
     * 变更操作者后保留原始创建信息；后台执行时仍可更新时间。
     */
    @Test
    void fillsAuditFieldsAcrossSessionChanges() {
        MybatisPlusMetaObjHandler handler = new MybatisPlusMetaObjHandler();
        BaseEntity entity = new BaseEntity() {
        };
        MetaObject metaObject = SystemMetaObject.forObject(entity);
        MockHttpServletRequest request = new MockHttpServletRequest();
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
        try {
            request.setAttribute(LoginConstants.PLAYER_ID, 7L);
            handler.insertFill(metaObject);
            LocalDateTime created = entity.getCreatedTime();
            assertNotNull(created);
            assertEquals(created, entity.getUpdatedTime());
            assertEquals(7L, entity.getUpdatedBy());
            request.setAttribute(LoginConstants.PLAYER_ID, 9L);
            handler.updateFill(metaObject);
            assertEquals(7L, entity.getCreatedBy());
            assertEquals(created, entity.getCreatedTime());
            assertEquals(9L, entity.getUpdatedBy());
        } finally {
            RequestContextHolder.resetRequestAttributes();
        }
        handler.updateFill(metaObject);
        assertEquals(9L, entity.getUpdatedBy());
        BaseEntity background = new BaseEntity() {
        };
        handler.insertFill(SystemMetaObject.forObject(background));
        assertNull(background.getCreatedBy());
        assertNotNull(background.getUpdatedTime());
    }
}
