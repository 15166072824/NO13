package com.mall.mall.api.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class UserSegmentStatisticsVO {
    private String userSegment;
    private Integer userCount;
    private Integer orderCount;
    private BigDecimal totalAmount;
    private BigDecimal avgOrderAmount;
}
