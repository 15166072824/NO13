package com.mall.mall.api.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class AbnormalOrderVO {
    private Long orderId;
    private String orderNo;
    private Long userId;
    private String nickName;
    private BigDecimal totalAmount;
    private Byte orderStatus;
    private String orderStatusString;
    private Date createTime;
    private String abnormalType;
}
