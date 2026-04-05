package com.mall.mall.service;

import com.mall.mall.util.PageResult;
import java.util.Map;
import java.util.List;

public interface MallOrderStatsService {
    
    /**
     * 多维度订单统计
     * @param params 查询参数
     * @return 统计结果
     */
    Map<String, Object> multiDimensionStats(Map<String, Object> params);
    
    /**
     * 时间分片分析
     * @param params 查询参数
     * @return 分析结果
     */
    Map<String, Object> timeSliceAnalysis(Map<String, Object> params);
    
    /**
     * 异常订单检测
     * @param params 查询参数
     * @return 异常订单列表
     */
    PageResult detectAbnormalOrders(Map<String, Object> params);
    
    /**
     * 用户分层统计
     * @param params 查询参数
     * @return 分层统计结果
     */
    Map<String, Object> userLayerStats(Map<String, Object> params);
    
    /**
     * 交易金额趋势计算
     * @param params 查询参数
     * @return 趋势数据
     */
    Map<String, Object> transactionTrend(Map<String, Object> params);
    
    /**
     * 聚合报表生成
     * @param params 查询参数
     * @return 聚合报表数据
     */
    Map<String, Object> generateAggregateReport(Map<String, Object> params);
}
