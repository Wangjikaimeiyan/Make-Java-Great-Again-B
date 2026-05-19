package com.example.Service.Manage;

import com.example.Pojo.DishesSales;
import com.example.Pojo.MangerOrderDto;
import com.example.Pojo.OrderDishesDto;

import java.util.List;

public interface OrderService {
    List<DishesSales> allSales();

    List<MangerOrderDto> allNotPay();

    List<MangerOrderDto> allNotFinish();
}
