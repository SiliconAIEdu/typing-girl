package com.lab.web.page;

import io.swagger.v3.oas.annotations.media.Schema;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

import lombok.Data;

import java.io.Serializable;

/**
 * 分页入参数据
 *
 * @author shaoyingle
 * @since 2022/4/22 10:11
 */
@Data
@Schema(description = "分页入参数据")
public class PageParam implements Serializable {

    @Schema(description = "当前页码，从1开始", defaultValue = "1")
    @NotNull
    @Min(1)
    private Integer page = 1;

    @Schema(description = "每页显示记录数，最大不超过200", defaultValue = "20")
    @NotNull
    @Min(1)
    @Max(value = 200)
    private Integer limit = 20;

    @Schema(description = "排序字段")
    private String orderField;

    @Schema(description = "排序方式，可选值(asc、desc)")
    private String order;

}
