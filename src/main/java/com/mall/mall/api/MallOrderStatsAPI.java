package com.mall.mall.api;

import com.mall.mall.service.MallOrderStatsService;
import com.mall.mall.util.Result;
import com.mall.mall.util.ResultGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/order-stats")
public class MallOrderStatsAPI {

    @Autowired
    private MallOrderStatsService mallOrderStatsService;

    /**
     * 多维度订单统计
     */
    @PostMapping("/multi-dimension")
    public Result multiDimensionStats(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = mallOrderStatsService.multiDimensionStats(params);
        return ResultGenerator.genSuccessResult(result);
    }

    /**
     * 时间分片分析
     */
    @PostMapping("/time-slice")
    public Result timeSliceAnalysis(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = mallOrderStatsService.timeSliceAnalysis(params);
        return ResultGenerator.genSuccessResult(result);
    }

    /**
     * 异常订单检测
     */
    @PostMapping("/abnormal-detect")
    public Result detectAbnormalOrders(@RequestBody Map<String, Object> params) {
        return ResultGenerator.genSuccessResult(mallOrderStatsService.detectAbnormalOrders(params));
    }

    /**
     * 用户分层统计
     */
    @PostMapping("/user-layer")
    public Result userLayerStats(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = mallOrderStatsService.userLayerStats(params);
        return ResultGenerator.genSuccessResult(result);
    }

    /**
     * 交易金额趋势计算
     */
    @PostMapping("/transaction-trend")
    public Result transactionTrend(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = mallOrderStatsService.transactionTrend(params);
        return ResultGenerator.genSuccessResult(result);
    }

    /**
     * 聚合报表生成
     */
    @PostMapping("/aggregate-report")
    public Result generateAggregateReport(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = mallOrderStatsService.generateAggregateReport(params);
        return ResultGenerator.genSuccessResult(result);
    }
}
