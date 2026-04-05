package com.mall.mall;

import com.mall.mall.api.MallOrderStatsAPI;
import com.mall.mall.service.MallOrderStatsService;
import com.mall.mall.util.PageResult;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class MallOrderStatsTests {

    @Autowired
    private MallOrderStatsService mallOrderStatsService;

    @Test
    public void testMultiDimensionStats() {
        Map<String, Object> params = new HashMap<>();
        Map<String, Object> result = mallOrderStatsService.multiDimensionStats(params);
        assertNotNull(result);
        assertTrue(result.containsKey("statusDistribution"));
        assertTrue(result.containsKey("payTypeDistribution"));
        assertTrue(result.containsKey("amountDistribution"));
        assertTrue(result.containsKey("totalOrders"));
        assertTrue(result.containsKey("totalAmount"));
        assertTrue(result.containsKey("avgAmount"));
        System.out.println("Multi-dimension stats test passed: " + result);
    }

    @Test
    public void testTimeSliceAnalysis() {
        Map<String, Object> params = new HashMap<>();
        Map<String, Object> result = mallOrderStatsService.timeSliceAnalysis(params);
        assertNotNull(result);
        assertTrue(result.containsKey("dailyStats"));
        assertTrue(result.containsKey("hourlyStats"));
        System.out.println("Time slice analysis test passed: " + result);
    }

    @Test
    public void testDetectAbnormalOrders() {
        Map<String, Object> params = new HashMap<>();
        params.put("page", 1);
        params.put("limit", 10);
        PageResult result = mallOrderStatsService.detectAbnormalOrders(params);
        assertNotNull(result);
        assertTrue(result.getList() != null);
        System.out.println("Abnormal orders detection test passed: " + result);
    }

    @Test
    public void testUserLayerStats() {
        Map<String, Object> params = new HashMap<>();
        Map<String, Object> result = mallOrderStatsService.userLayerStats(params);
        assertNotNull(result);
        assertTrue(result.containsKey("userLayer"));
        assertTrue(result.containsKey("totalUsers"));
        System.out.println("User layer stats test passed: " + result);
    }

    @Test
    public void testTransactionTrend() {
        Map<String, Object> params = new HashMap<>();
        Map<String, Object> result = mallOrderStatsService.transactionTrend(params);
        assertNotNull(result);
        assertTrue(result.containsKey("trendData"));
        System.out.println("Transaction trend test passed: " + result);
    }

    @Test
    public void testGenerateAggregateReport() {
        Map<String, Object> params = new HashMap<>();
        Map<String, Object> result = mallOrderStatsService.generateAggregateReport(params);
        assertNotNull(result);
        assertTrue(result.containsKey("multiDimensionStats"));
        assertTrue(result.containsKey("timeSliceAnalysis"));
        assertTrue(result.containsKey("userLayerStats"));
        assertTrue(result.containsKey("transactionTrend"));
        assertTrue(result.containsKey("completionRate"));
        assertTrue(result.containsKey("avgPayTime"));
        System.out.println("Aggregate report test passed: " + result);
    }
}
