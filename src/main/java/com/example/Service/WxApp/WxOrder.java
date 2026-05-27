package com.example.Service.WxApp;

import com.example.Pojo.OrderSubmitDTO;
import com.example.Pojo.Result;

public interface WxOrder {
//    下单逻辑
    Result order(OrderSubmitDTO dto);

    Result getUnPayOrder(String openId);

    Result getPayOrder(String openId);

    Result getProcessingOrder(String openId);

    Result getFinishOrder(String openId);

    Result toPay(String orderId);

    Result cancelOrder(String orderId);
}
