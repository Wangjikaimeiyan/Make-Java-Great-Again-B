package com.example.Service.Manage;

import com.example.Pojo.*;
import jakarta.servlet.http.HttpServletResponse;

import java.math.BigDecimal;
import java.util.List;

public interface OrderService {
    List<DishesSales> allSales();

    PageResultDTO<MangerOrderDto> allNotPay(Integer pageNum, Integer pageSize);

    PageResultDTO<MangerOrderDto> allNotFinish(Integer pageNum, Integer pageSize);

    PageResultDTO<MangerOrderDto> allInProgress(Integer pageNum, Integer pageSize);

    PageResultDTO<MangerOrderDto> allFinished(Integer pageNum, Integer pageSize);

    Result acceptOrder(String orderId);

    Result rejectOrder(String orderId);

    Result finishOrder(String orderId);

    MangerOrderDto queryOrderById(String orderId);

    BigDecimal queryTodayTurnover();

    BigDecimal queryAllTurnover();

    void clearNotPayOrder();

    Result serviceOrder(String orderId);

    void getExcel(HttpServletResponse response);
}
