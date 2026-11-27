package com.lab.modules.progress.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.lab.constant.LoginConstants;
import com.lab.modules.progress.service.impl.TypingProgressServiceImpl;
import com.lab.exception.GlobalException;
import com.lab.modules.progress.entity.TypingProgressEntity;
import com.lab.modules.progress.mapper.TypingProgressMapper;
import com.lab.modules.progress.params.DraftParam;
import com.lab.modules.progress.params.RunParam;

import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PracticeDraftTest {
    /**
     * 验证暂停、另一设备读取、并发旧版本与完成后的清理。
     */
    @Test
    void resumesAndSettlesOnlyTheCurrentCheckpoint() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setAttribute(LoginConstants.PLAYER_ID, 7L);
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            TypingProgressMapper typingProgressMapper = mock(TypingProgressMapper.class);
            TypingProgressEntity row = new TypingProgressEntity();
            row.setSnapshot("{}");
            when(typingProgressMapper.selectById(7L)).thenReturn(row);
            when(typingProgressMapper.updateById(any(TypingProgressEntity.class))).thenAnswer(call -> {
                row.setSnapshot(call.getArgument(0, TypingProgressEntity.class).getSnapshot());
                return 1;
            });
            TypingProgressService typingProgressService = new TypingProgressServiceImpl(typingProgressMapper, objectMapper, new GameCatalog(objectMapper));
            UUID run = UUID.randomUUID();
            ObjectNode draft = objectMapper.createObjectNode().put("runId", run.toString()).put("lessonId", "key-home").put("task", 0).put("offset", 1);
            draft.putArray("tasks").addObject().put("text", "fj");
            DraftParam save = new DraftParam(null, UUID.randomUUID(), Map.of("key-home", 1), draft);
            assertEquals(save.version(), typingProgressService.saveDraft(save));
            assertEquals(save.version(), typingProgressService.saveDraft(save));
            assertEquals(draft, typingProgressService.load().getDraft());
            assertThrows(GlobalException.class, () -> typingProgressService.saveDraft(new DraftParam(null, UUID.randomUUID(), Map.of(), null)));
            typingProgressService.settle(new RunParam(UUID.randomUUID(), "key-home", 1, 0, 1, 0, true, Map.of(), 1, null));
            assertEquals(draft, typingProgressService.load().getDraft());
            typingProgressService.settle(new RunParam(run, "key-home", 2, 0, 2, 0, true, Map.of(), 2, null));
            assertNull(typingProgressService.load().getDraft());
            assertNotEquals(save.version(), typingProgressService.load().getDraftVersion());
            assertEquals(1, typingProgressService.load().getAttempts().get("key-home"));
        } finally {
            RequestContextHolder.resetRequestAttributes();
        }
    }
}
