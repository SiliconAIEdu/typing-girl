package com.lab.web.page;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PageDataTest {
    /**
     * MyBatis-Plus 的 long 总数在分页响应中保留完整精度。
     */
    @Test
    void preservesLargeTotals() {
        long total = (long) Integer.MAX_VALUE + 1;
        assertEquals(total, new PageData<>(List.of(), total).getTotal());
    }
}
