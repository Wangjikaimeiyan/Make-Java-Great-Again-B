package com.example.Mapper.Manage;

import com.example.Pojo.DishesSales;
import com.example.Pojo.MangerOrderDto;
import com.example.Pojo.OrderDishesDto;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface OrderMapper {
//    查询所有销量，只查询前10条
    List<DishesSales> allSales();

//    获取所有未支付订单
    List<MangerOrderDto> allNotPay();

//    获取所有未接单
    List<MangerOrderDto> allNotFinish();

//    获取订单的菜品
    List<OrderDishesDto> selectDishesByOrderIds(String orderId);

//    查询订单进行中的订单
    List<MangerOrderDto> allInProgress();

//    已完成订单
    List<MangerOrderDto> allFinished();
}
