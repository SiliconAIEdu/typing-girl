package com.lab.modules.progress.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lab.modules.progress.dto.*;
import com.lab.exception.GlobalException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.io.*;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class GameCatalog {
    private final Map<String, LessonDTO> lessons;
    private final Map<Integer, PoolDTO> pools;

    /**
     * 启动时读取与前端课程及卡池对应的结算规则。
     */
    public GameCatalog(ObjectMapper objectMapper) throws IOException {
        try (InputStream input = getClass().getResourceAsStream("/typing-catalog.json")) {
            com.fasterxml.jackson.databind.JsonNode catalog = objectMapper.readTree(input);
            lessons = Arrays.stream(objectMapper.treeToValue(catalog.required("lessons"), LessonDTO[].class)).collect(Collectors.toUnmodifiableMap(LessonDTO::id, Function.identity()));
            pools = Arrays.stream(objectMapper.treeToValue(catalog.required("pools"), PoolDTO[].class)).collect(Collectors.toUnmodifiableMap(PoolDTO::tier, Function.identity()));
        }
    }

    /**
     * 只接受目录中存在的课程。
     */
    public LessonDTO lesson(String id) {
        LessonDTO lesson = lessons.get(id);
        if (lesson == null) {
            throw new GlobalException(HttpStatus.BAD_REQUEST.value(), "课程不存在");
        }
        return lesson;
    }

    /**
     * 返回指定等级的卡池及售价。
     */
    public PoolDTO pool(int tier) {
        return pools.get(tier);
    }
}
