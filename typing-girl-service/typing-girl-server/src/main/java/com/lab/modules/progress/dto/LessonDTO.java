package com.lab.modules.progress.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.*;
import javax.validation.constraints.*;

@Schema(description = "结算使用的课程资料")
public record LessonDTO(
        @Schema(description = "课程编号") String id,
        @Schema(description = "课程名称") String title,
        @Schema(description = "课程类别") String kind,
        @Schema(description = "是否中文输入") boolean ime,
        @Schema(description = "是否故事课程") boolean story) {
}
