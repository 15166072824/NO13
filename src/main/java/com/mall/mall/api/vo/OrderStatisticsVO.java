package com.mall.mall.api.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class OrderStatisticsVO {
    private Integer totalOrders;
    private Integer totalPaidOrders;
    private Integer totalUnpaidOrders;
    private Integer totalCompletedOrders;
    private Integer totalCancelledOrders;
    private BigDecimal totalAmount;
    private BigDecimal paidAmount;
    private BigDecimal avgOrderAmount;
    private BigDecimal avgPaidOrderAmount;
}
