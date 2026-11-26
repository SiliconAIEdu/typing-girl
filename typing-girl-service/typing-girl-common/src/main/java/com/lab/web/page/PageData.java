package com.lab.web.page;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 分页工具类
 *
 * @author shaoyingle
 */
@Data
@Schema(description = "分页数据")
public class PageData<T> implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "总记录数")
    private long total;

    @Schema(description = "下一页数")
    private int nextPage;

    @Schema(description = "更新时间")
    private String updateTime;

    @Schema(description = "列表数据")
    private List<T> list;

    /**
     * 分页
     *
     * @param list  列表数据
     * @param total 总记录数
     */
    public PageData(List<T> list, long total) {
        this.list = list;
        this.total = total;
    }

    /**
     * 分页 分页返回添加更新时间字段
     *
     * @param list
     * @param total
     * @param updateTime
     */
    public PageData(List<T> list, long total, String updateTime) {
        this.list = list;
        this.total = total;
        this.updateTime = updateTime;
    }

    public PageData(List<T> list, int total, int nextPage) {
        this.total = total;
        this.nextPage = nextPage;
        this.list = list;
    }


    public PageData(List<T> list, Long total, Long nextPage) {
        this.total = total;
        this.nextPage = Math.toIntExact(nextPage);
        this.list = list;
    }

    /**
     * 分页
     */
    public PageData() {
        this.list = new ArrayList<>();
        this.total = 0;
    }
}
