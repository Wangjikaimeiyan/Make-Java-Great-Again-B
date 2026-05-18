package com.example.Pojo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class MangerOrderDto {
    private String UserUrl;
    private String NickName;
//    订单id
    private String orderId;
//    下单时间
    private String orderTime;
//    支付时间
    private String payTime;
//    支付状态0：未支付 1：未接单 5进行中 2：完成 3：客户取消
    private String Status;
//    remark
    private String remark;
//    顾客id
    private String userId;
//    总价格
    private BigDecimal totalPrice;
//    菜品子集合
    private List<OrderDishesDto> dishesDtos;
}
