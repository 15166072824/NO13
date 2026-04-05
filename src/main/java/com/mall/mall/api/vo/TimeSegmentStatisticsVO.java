package com.mall.mall.api.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class TimeSegmentStatisticsVO {
    private String timeSegment;
    private Integer orderCount;
    private Integer paidOrderCount;
    private BigDecimal totalAmount;
    private BigDecimal paidAmount;
}
