package com.lab.modules.progress.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.*;
import javax.validation.constraints.*;

@Schema(description = "课程掌握程度")
public record SkillDTO(
        @Schema(description = "独立达标次数") int stable,
        @Schema(description = "最佳准确率") int best,
        @Schema(description = "结算次数") int visits) {
}
