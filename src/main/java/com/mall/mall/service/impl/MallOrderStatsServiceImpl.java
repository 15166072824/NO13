package com.mall.mall.service.impl;

import com.mall.mall.dao.MallOrderMapper;
import com.mall.mall.entity.MallOrder;
import com.mall.mall.service.MallOrderStatsService;
import com.mall.mall.util.PageQueryUtil;
import com.mall.mall.util.PageResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class MallOrderStatsServiceImpl implements MallOrderStatsService {

    @Autowired
    private MallOrderMapper mallOrderMapper;

    @Override
    public Map<String, Object> multiDimensionStats(Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        
        // 订单状态分布
        List<MallOrder> allOrders = getAllOrders(params);
        Map<Integer, Long> statusDistribution = allOrders.stream()
                .collect(Collectors.groupingBy(MallOrder::getOrderStatus, Collectors.counting()));
        result.put("statusDistribution", statusDistribution);
        
        // 支付方式分布
        Map<Integer, Long> payTypeDistribution = allOrders.stream()
                .collect(Collectors.groupingBy(MallOrder::getPayType, Collectors.counting()));
        result.put("payTypeDistribution", payTypeDistribution);
        
        // 订单金额分布
        Map<String, Long> amountDistribution = allOrders.stream()
                .collect(Collectors.groupingBy(order -> {
                    int totalPrice = order.getTotalPrice();
                    if (totalPrice < 100) return "<100";
                    if (totalPrice < 500) return "100-500";
                    if (totalPrice < 1000) return "500-1000";
                    return ">=1000";
                }, Collectors.counting()));
        result.put("amountDistribution", amountDistribution);
        
        // 总订单数
        result.put("totalOrders", allOrders.size());
        
        // 总交易金额
        int totalAmount = allOrders.stream().mapToInt(MallOrder::getTotalPrice).sum();
        result.put("totalAmount", totalAmount);
        
        // 平均订单金额
        double avgAmount = allOrders.isEmpty() ? 0 : (double) totalAmount / allOrders.size();
        result.put("avgAmount", avgAmount);
        
        return result;
    }

    @Override
    public Map<String, Object> timeSliceAnalysis(Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        List<MallOrder> allOrders = getAllOrders(params);
        
        // 按天统计
        Map<String, Map<String, Object>> dailyStats = new LinkedHashMap<>();
        allOrders.forEach(order -> {
            Date createTime = order.getCreateTime();
            String dateKey = formatDate(createTime, "yyyy-MM-dd");
            dailyStats.computeIfAbsent(dateKey, k -> new HashMap<String, Object>() {{
                put("orderCount", 0L);
                put("amount", 0);
            }});
            Map<String, Object> dayStats = dailyStats.get(dateKey);
            dayStats.put("orderCount", (Long) dayStats.get("orderCount") + 1);
            dayStats.put("amount", (Integer) dayStats.get("amount") + order.getTotalPrice());
        });
        result.put("dailyStats", dailyStats);
        
        // 按小时统计
        Map<String, Map<String, Object>> hourlyStats = new LinkedHashMap<>();
        allOrders.forEach(order -> {
            Date createTime = order.getCreateTime();
            String hourKey = formatDate(createTime, "HH");
            hourlyStats.computeIfAbsent(hourKey, k -> new HashMap<String, Object>() {{
                put("orderCount", 0L);
                put("amount", 0);
            }});
            Map<String, Object> hourStats = hourlyStats.get(hourKey);
            hourStats.put("orderCount", (Long) hourStats.get("orderCount") + 1);
            hourStats.put("amount", (Integer) hourStats.get("amount") + order.getTotalPrice());
        });
        result.put("hourlyStats", hourlyStats);
        
        return result;
    }

    @Override
    public PageResult detectAbnormalOrders(Map<String, Object> params) {
        List<MallOrder> allOrders = getAllOrders(params);
        
        // 异常订单检测逻辑
        List<MallOrder> abnormalOrders = allOrders.stream()
                .filter(order -> {
                    // 金额异常（大于10000）
                    if (order.getTotalPrice() > 10000) return true;
                    // 未支付且创建时间超过24小时
                    if (order.getPayStatus() == 0 && isOlderThan24Hours(order.getCreateTime())) return true;
                    return false;
                })
                .collect(Collectors.toList());
        
        // 分页处理
        int page = params.get("page") != null ? (int) params.get("page") : 1;
        int limit = params.get("limit") != null ? (int) params.get("limit") : 10;
        int start = (page - 1) * limit;
        int end = Math.min(start + limit, abnormalOrders.size());
        List<MallOrder> pageOrders = start >= abnormalOrders.size() ? new ArrayList<>() : abnormalOrders.subList(start, end);
        
        return new PageResult(pageOrders, abnormalOrders.size(), limit, page);
    }

    @Override
    public Map<String, Object> userLayerStats(Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        List<MallOrder> allOrders = getAllOrders(params);
        
        // 按用户分组统计
        Map<Long, List<MallOrder>> userOrdersMap = allOrders.stream()
                .collect(Collectors.groupingBy(MallOrder::getUserId));
        
        // 用户分层
        Map<String, Integer> userLayer = new HashMap<>();
        userLayer.put("highValue", 0); // 高价值用户（订单数>10或总金额>5000）
        userLayer.put("mediumValue", 0); // 中等价值用户（订单数5-10或总金额1000-5000）
        userLayer.put("lowValue", 0); // 低价值用户（订单数<5或总金额<1000）
        
        userOrdersMap.forEach((userId, orders) -> {
            int orderCount = orders.size();
            int totalAmount = orders.stream().mapToInt(MallOrder::getTotalPrice).sum();
            
            if (orderCount > 10 || totalAmount > 5000) {
                userLayer.put("highValue", userLayer.get("highValue") + 1);
            } else if (orderCount >= 5 || totalAmount >= 1000) {
                userLayer.put("mediumValue", userLayer.get("mediumValue") + 1);
            } else {
                userLayer.put("lowValue", userLayer.get("lowValue") + 1);
            }
        });
        
        result.put("userLayer", userLayer);
        result.put("totalUsers", userOrdersMap.size());
        
        return result;
    }

    @Override
    public Map<String, Object> transactionTrend(Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        List<MallOrder> allOrders = getAllOrders(params);
        
        // 按日期排序
        allOrders.sort(Comparator.comparing(MallOrder::getCreateTime));
        
        // 计算每日交易金额
        Map<String, Integer> dailyAmount = new LinkedHashMap<>();
        allOrders.forEach(order -> {
            String dateKey = formatDate(order.getCreateTime(), "yyyy-MM-dd");
            dailyAmount.put(dateKey, dailyAmount.getOrDefault(dateKey, 0) + order.getTotalPrice());
        });
        
        // 计算趋势（环比增长）
        List<Map<String, Object>> trendData = new ArrayList<>();
        List<String> dates = new ArrayList<>(dailyAmount.keySet());
        for (int i = 0; i < dates.size(); i++) {
            String date = dates.get(i);
            int amount = dailyAmount.get(date);
            Map<String, Object> dataPoint = new HashMap<>();
            dataPoint.put("date", date);
            dataPoint.put("amount", amount);
            
            if (i > 0) {
                String prevDate = dates.get(i - 1);
                int prevAmount = dailyAmount.get(prevDate);
                double growthRate = prevAmount > 0 ? (double) (amount - prevAmount) / prevAmount * 100 : 0;
                dataPoint.put("growthRate", growthRate);
            } else {
                dataPoint.put("growthRate", 0);
            }
            
            trendData.add(dataPoint);
        }
        
        result.put("trendData", trendData);
        return result;
    }

    @Override
    public Map<String, Object> generateAggregateReport(Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        
        // 调用其他统计方法获取数据
        result.put("multiDimensionStats", multiDimensionStats(params));
        result.put("timeSliceAnalysis", timeSliceAnalysis(params));
        result.put("userLayerStats", userLayerStats(params));
        result.put("transactionTrend", transactionTrend(params));
        
        // 额外的聚合数据
        List<MallOrder> allOrders = getAllOrders(params);
        
        // 订单完成率
        long completedOrders = allOrders.stream().filter(order -> order.getOrderStatus() == 4).count();
        double completionRate = allOrders.isEmpty() ? 0 : (double) completedOrders / allOrders.size() * 100;
        result.put("completionRate", completionRate);
        
        // 平均支付时间（从创建到支付）
        double avgPayTime = allOrders.stream()
                .filter(order -> order.getPayTime() != null)
                .mapToLong(order -> order.getPayTime().getTime() - order.getCreateTime().getTime())
                .average()
                .orElse(0);
        result.put("avgPayTime", avgPayTime / (1000 * 60)); // 转换为分钟
        
        return result;
    }

    /**
     * 获取所有符合条件的订单
     */
    private List<MallOrder> getAllOrders(Map<String, Object> params) {
        // 这里简化处理，实际应该根据参数查询数据库
        // 目前返回所有订单
        PageQueryUtil pageUtil = new PageQueryUtil(new HashMap<>());
        pageUtil.setLimit(10000); // 设置一个较大的限制
        return mallOrderMapper.findMallOrderList(pageUtil);
    }

    /**
     * 格式化日期
     */
    private String formatDate(Date date, String pattern) {
        if (date == null) return "";
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat(pattern);
        return sdf.format(date);
    }

    /**
     * 判断是否超过24小时
     */
    private boolean isOlderThan24Hours(Date date) {
        if (date == null) return false;
        long diff = System.currentTimeMillis() - date.getTime();
        return diff > 24 * 60 * 60 * 1000;
    }
}
