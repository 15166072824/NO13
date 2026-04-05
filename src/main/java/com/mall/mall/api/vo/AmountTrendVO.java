package com.mall.mall.api.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class AmountTrendVO {
    private String period;
    private BigDecimal totalAmount;
    private BigDecimal paidAmount;
    private Integer orderCount;
    private Integer paidOrderCount;
}
