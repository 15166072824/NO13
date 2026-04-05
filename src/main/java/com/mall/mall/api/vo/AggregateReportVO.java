package com.mall.mall.api.vo;

import lombok.Data;

import java.util.List;

@Data
public class AggregateReportVO {
    private OrderStatisticsVO overview;
    private List<TimeSegmentStatisticsVO> timeSegmentData;
    private List<AbnormalOrderVO> abnormalOrders;
    private List<UserSegmentStatisticsVO> userSegmentData;
    private List<AmountTrendVO> amountTrendData;
}
