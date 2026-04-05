/**
 * Copyright (C), 2020-2020
 * FileName: MallOrderMapper
 * Author:   Kingsman
 * Date:     2020/6/8 2:45
 * Description:
 */

package com.mall.mall.dao;

import com.mall.mall.api.vo.*;
import com.mall.mall.entity.MallOrder;
import com.mall.mall.util.PageQueryUtil;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.util.List;

public interface MallOrderMapper {
    int deleteByPrimaryKey(Long orderId);

    int insert(MallOrder record);

    int insertSelective(MallOrder record);

    MallOrder selectByPrimaryKey(Long orderId);

    MallOrder selectByOrderNo(String orderNo);

    int updateByPrimaryKeySelective(MallOrder record);

    int updateByPrimaryKey(MallOrder record);

    List<MallOrder> findMallOrderList(PageQueryUtil pageUtil);

    int getTotalMallOrders(PageQueryUtil pageUtil);

    List<MallOrder> selectByPrimaryKeys(@Param("orderIds") List<Long> orderIds);

    int checkOut(@Param("orderIds") List<Long> orderIds);

    int closeOrder(@Param("orderIds") List<Long> orderIds, @Param("orderStatus") int orderStatus);

    int checkDone(@Param("orderIds") List<Long> asList);

    @Select("SELECT COUNT(*) FROM tb_newbee_mall_order WHERE is_deleted = 0")
    Integer getTotalOrderCount();

    @Select("SELECT COUNT(*) FROM tb_newbee_mall_order WHERE is_deleted = 0 AND pay_status = 1")
    Integer getPaidOrderCount();

    @Select("SELECT COUNT(*) FROM tb_newbee_mall_order WHERE is_deleted = 0 AND pay_status = 0")
    Integer getUnpaidOrderCount();

    @Select("SELECT COUNT(*) FROM tb_newbee_mall_order WHERE is_deleted = 0 AND order_status = 4")
    Integer getCompletedOrderCount();

    @Select("SELECT COUNT(*) FROM tb_newbee_mall_order WHERE is_deleted = 0 AND order_status < 0")
    Integer getCancelledOrderCount();

    @Select("SELECT IFNULL(SUM(total_price), 0) FROM tb_newbee_mall_order WHERE is_deleted = 0")
    BigDecimal getTotalAmount();

    @Select("SELECT IFNULL(SUM(total_price), 0) FROM tb_newbee_mall_order WHERE is_deleted = 0 AND pay_status = 1")
    BigDecimal getPaidAmount();

    @Select("SELECT DATE_FORMAT(create_time, '%Y-%m-%d') AS time_segment, COUNT(*) AS order_count, " +
            "SUM(CASE WHEN pay_status = 1 THEN 1 ELSE 0 END) AS paid_order_count, " +
            "IFNULL(SUM(total_price), 0) AS total_amount, " +
            "IFNULL(SUM(CASE WHEN pay_status = 1 THEN total_price ELSE 0 END), 0) AS paid_amount " +
            "FROM tb_newbee_mall_order WHERE is_deleted = 0 GROUP BY DATE_FORMAT(create_time, '%Y-%m-%d') ORDER BY time_segment DESC")
    List<TimeSegmentStatisticsVO> getTimeSegmentStatistics(@Param("timeType") String timeType);

    @Select("SELECT o.order_id, o.order_no, o.user_id, u.nick_name, o.total_price, o.order_status, " +
            "CASE o.order_status WHEN -1 THEN '手动关闭' WHEN -2 THEN '超时关闭' WHEN -3 THEN '商家关闭' ELSE '异常订单' END AS order_status_string, " +
            "o.create_time, '订单金额异常' AS abnormal_type " +
            "FROM tb_newbee_mall_order o LEFT JOIN tb_newbee_mall_user u ON o.user_id = u.user_id " +
            "WHERE o.is_deleted = 0 AND o.total_price > 10000 " +
            "UNION " +
            "SELECT o.order_id, o.order_no, o.user_id, u.nick_name, o.total_price, o.order_status, " +
            "CASE o.order_status WHEN -1 THEN '手动关闭' WHEN -2 THEN '超时关闭' WHEN -3 THEN '商家关闭' ELSE '异常订单' END AS order_status_string, " +
            "o.create_time, '未支付超时' AS abnormal_type " +
            "FROM tb_newbee_mall_order o LEFT JOIN tb_newbee_mall_user u ON o.user_id = u.user_id " +
            "WHERE o.is_deleted = 0 AND o.pay_status = 0 AND o.create_time < DATE_SUB(NOW(), INTERVAL 24 HOUR)")
    List<AbnormalOrderVO> getAbnormalOrders();

    @Select("SELECT '高价值用户' AS user_segment, COUNT(DISTINCT o.user_id) AS user_count, " +
            "COUNT(*) AS order_count, IFNULL(SUM(o.total_price), 0) AS total_amount, " +
            "IFNULL(AVG(o.total_price), 0) AS avg_order_amount " +
            "FROM tb_newbee_mall_order o WHERE o.is_deleted = 0 AND o.user_id IN " +
            "(SELECT user_id FROM tb_newbee_mall_order WHERE is_deleted = 0 GROUP BY user_id HAVING SUM(total_price) > 1000) " +
            "UNION ALL " +
            "SELECT '中价值用户' AS user_segment, COUNT(DISTINCT o.user_id) AS user_count, " +
            "COUNT(*) AS order_count, IFNULL(SUM(o.total_price), 0) AS total_amount, " +
            "IFNULL(AVG(o.total_price), 0) AS avg_order_amount " +
            "FROM tb_newbee_mall_order o WHERE o.is_deleted = 0 AND o.user_id IN " +
            "(SELECT user_id FROM tb_newbee_mall_order WHERE is_deleted = 0 GROUP BY user_id HAVING SUM(total_price) BETWEEN 100 AND 1000) " +
            "UNION ALL " +
            "SELECT '低价值用户' AS user_segment, COUNT(DISTINCT o.user_id) AS user_count, " +
            "COUNT(*) AS order_count, IFNULL(SUM(o.total_price), 0) AS total_amount, " +
            "IFNULL(AVG(o.total_price), 0) AS avg_order_amount " +
            "FROM tb_newbee_mall_order o WHERE o.is_deleted = 0 AND o.user_id IN " +
            "(SELECT user_id FROM tb_newbee_mall_order WHERE is_deleted = 0 GROUP BY user_id HAVING SUM(total_price) < 100)")
    List<UserSegmentStatisticsVO> getUserSegmentStatistics();

    @Select("SELECT DATE_FORMAT(create_time, '%Y-%m') AS period, " +
            "IFNULL(SUM(total_price), 0) AS total_amount, " +
            "IFNULL(SUM(CASE WHEN pay_status = 1 THEN total_price ELSE 0 END), 0) AS paid_amount, " +
            "COUNT(*) AS order_count, " +
            "SUM(CASE WHEN pay_status = 1 THEN 1 ELSE 0 END) AS paid_order_count " +
            "FROM tb_newbee_mall_order WHERE is_deleted = 0 GROUP BY DATE_FORMAT(create_time, '%Y-%m') ORDER BY period DESC")
    List<AmountTrendVO> getAmountTrend(@Param("periodType") String periodType);
}

/**
 * 〈一句话功能简述〉<br> 
 * 〈〉
 *
 * @author Kingsman
 * @create 2020/6/8
 * @since 1.0.0
 */