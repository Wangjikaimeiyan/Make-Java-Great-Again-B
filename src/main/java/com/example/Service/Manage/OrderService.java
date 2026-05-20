package com.example.Service.Manage;

import com.example.Pojo.DishesSales;
import com.example.Pojo.MangerOrderDto;
import com.example.Pojo.OrderDishesDto;
import com.example.Pojo.PageResultDTO;

import java.util.List;

public interface OrderService {
    List<DishesSales> allSales();

    PageResultDTO<MangerOrderDto> allNotPay(Integer pageNum, Integer pageSize);

    PageResultDTO<MangerOrderDto> allNotFinish(Integer pageNum, Integer pageSize);

    Object allInProgress(Integer pageNum, Integer pageSize);

    Object allFinished(Integer pageNum, Integer pageSize);
}
