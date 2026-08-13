package com.example.Controller.Manage;

import com.example.Pojo.DishesSales;
import com.example.Pojo.MangerOrderDto;
import com.example.Pojo.Result;
import com.example.Service.Manage.OrderService;
import io.lettuce.core.dynamic.annotation.Param;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/Order")
public class OrderController {
    @Autowired
    private OrderService orderService;

    @GetMapping("/allSales")
    @Operation(summary = "查询所有销量")
    public Result allSales() {
        log.info("查询销量");
        List<DishesSales> dishesSales = orderService.allSales();
        return Result.success(dishesSales);
    }

    //    查询未支付订单(分页查询)
    @GetMapping("/allNotPay")
    @Operation(summary = "查询所有未支付订单")
    public Result allNotPay(@Param("pageNum") Integer pageNum, @Param("pageSize") Integer pageSize) {
        log.info("查询所有未支付订单");
        log.info("pageNum:{},pageSize:{}", pageNum, pageSize);
        return Result.success(orderService.allNotPay(pageNum, pageSize));
    }

    //    /allNotFinish
//    获取所有未接单(分页查询)
    @GetMapping("/allNotFinish")
    @Operation(summary = "获取所有未接单")
    public Result allNotFinish(@Param("pageNum") Integer pageNum, @Param("pageSize") Integer pageSize) {
        log.info("获取所有未接单");
        return Result.success(orderService.allNotFinish(pageNum, pageSize));
    }

    //      allInProgress
//    进行中订单
    @GetMapping("/allInProgress")
    @Operation(summary = "进行中订单")
    public Result allInProgress(@Param("pageNum") Integer pageNum, @Param("pageSize") Integer pageSize) {
        log.info("进行中订单");
        return Result.success(orderService.allInProgress(pageNum, pageSize));
    }

    //    allFinished
//    已完成
    @GetMapping("/allFinished")
    @Operation(summary = "已完成")
    public Result allFinished(@Param("pageNum") Integer pageNum, @Param("pageSize") Integer pageSize) {
        log.info("已完成");
        return Result.success(orderService.allFinished(pageNum, pageSize));
    }

    //    接单// 接单acceptOrder
//export const acceptOrder = (orderId) => request.put(`/Order/acceptOrder?orderId=${orderId}`)
    @PostMapping("/acceptOrder")
    @Operation(summary = "接单")
    public Result acceptOrder(@Param("orderId") String orderId) {
        log.info("接单");
        Result result = orderService.acceptOrder(orderId);
        return result;
    }

    //    // rejectOrder拒绝接单
//export const rejectOrder = (orderId) => request.post(`/Order/rejectOrder?orderId=${orderId}`)
    @PostMapping("/rejectOrder")
    @Operation(summary = "拒绝接单")
    public Result rejectOrder(@Param("orderId") String orderId) {
        log.info("拒绝接单");
        return orderService.rejectOrder(orderId);
    }

    // 完成进行中的订单
//    export const finishOrder = (orderId) => request.post(`/Order/finishOrder?orderId=${orderId}`)
    @PostMapping("/finishOrder")
    @Operation(summary = "完成进行中的订单")
    public Result finishOrder(@Param("orderId") String orderId) {
        log.info("完成进行中的订单");
        return orderService.finishOrder(orderId);
    }

    // 根据订单id查询订单
//    export const queryOrderById = (orderId) => request.get(`/Order/queryOrderById?orderId=${orderId}`)
    @GetMapping("/queryOrderById")
    @Operation(summary = "根据订单id查询订单")
    public Result queryOrderById(@Param("orderId") String orderId) {
        log.info("根据订单id查询订单");
        MangerOrderDto mangerOrderDto = orderService.queryOrderById(orderId);
        if (mangerOrderDto != null) {
            return Result.success(mangerOrderDto);
        } else {
            return Result.error("订单不存在");
        }
    }

    // 查询今日营业额
//    export const queryTodayTurnover = () => request.get(`/Order/TodayTurnover`)
    @GetMapping("/TodayTurnover")
    @Operation(summary = "查询今日营业额")
    public Result queryTodayTurnover() {
        log.info("查询今日营业额");
//        从redis获取数据
        BigDecimal todayTurnover = orderService.queryTodayTurnover();
        return Result.success(todayTurnover);
    }

    // 查询总营业额
//    export const queryAllTurnover = () => request.get(`/Order/AllTurnover`)
    @GetMapping("/AllTurnover")
    @Operation(summary = "查询总营业额")
    public Result queryAllTurnover() {
        log.info("查询总营业额");
        BigDecimal allTurnover = orderService.queryAllTurnover();
        return Result.success(allTurnover);
    }

    // 退款serviceOrder
//    export const serviceOrder = (orderId) => request.post(`/Order/serviceOrder?orderId=${orderId}`)
    @PostMapping("/serviceOrder")
    @Operation(summary = "退款")
    public Result serviceOrder(@Param("orderId") String orderId) {
        log.info("退款");
        return orderService.serviceOrder(orderId);
    }

//    数据统计，返回excel文件
    @GetMapping("/getExcel")
    @Operation(summary = "数据统计")
    public void getExcel(HttpServletResponse response) {
        log.info("数据统计");
//        通过IO流返回excel文件
        try {
          orderService.getExcel(response);
        } catch (Exception e) {
          throw new RuntimeException("数据统计失败", e);
        }
    }
}
























