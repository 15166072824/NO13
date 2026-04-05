/**
 * Copyright (C), 2020-2020
 * FileName: MallOrderService
 * Author:   Kingsman
 * Date:     2020/6/8 3:16
 * Description:
 */

package com.mall.mall.service;

import com.mall.mall.api.vo.*;
import com.mall.mall.api.vo.MallOrderDetailVO;
import com.mall.mall.api.vo.MallShoppingCartItemVO;
import com.mall.mall.entity.MallUser;
import com.mall.mall.entity.MallUserAddress;
import com.mall.mall.util.PageQueryUtil;
import com.mall.mall.util.PageResult;

import java.util.List;

public interface MallOrderService {

   MallOrderDetailVO getOrderDetailByOrderNo(String orderNo, Long userId);


    PageResult getMyOrders(PageQueryUtil pageUtil);


    String cancelOrder(String orderNo, Long userId);


    String finishOrder(String orderNo, Long userId);

    String paySuccess(String orderNo, int payType);

    String saveOrder(MallUser loginMallUser, MallUserAddress address, List<MallShoppingCartItemVO> itemsForSave);

    OrderStatisticsVO getOrderStatistics();

    List<TimeSegmentStatisticsVO> getTimeSegmentStatistics(String timeType);

    List<AbnormalOrderVO> getAbnormalOrders();

    List<UserSegmentStatisticsVO> getUserSegmentStatistics();

    List<AmountTrendVO> getAmountTrend(String periodType);

    AggregateReportVO getAggregateReport();
}


/**
 * 〈一句话功能简述〉<br> 
 * 〈订单功能〉
 *
 * @author Kingsman
 * @create 2020/6/8
 * @since 1.0.0
 */