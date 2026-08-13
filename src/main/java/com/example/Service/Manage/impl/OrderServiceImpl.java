package com.example.Service.Manage.impl;

import com.example.Mapper.Manage.OrderMapper;
import com.example.Pojo.*;
import com.example.Service.Manage.OrderService;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Slf4j
public class OrderServiceImpl implements OrderService {
    @Autowired
    private OrderMapper orderMapper;

    @Override
    public List<DishesSales> allSales() {
//        查询所有销量
        log.info("Service查询销量");
        return orderMapper.allSales();
    }

    //    查询所有未支付订单
    @Override
    public PageResultDTO<MangerOrderDto> allNotPay(Integer pageNum, Integer pageSize) {
        log.info("Service查询所有未支付订单");
//        分叉插件
        PageHelper.startPage(pageNum, pageSize);/* 分页插件 */
        List<MangerOrderDto> temp = orderMapper.allNotPay();

        Page<MangerOrderDto> p = (Page<MangerOrderDto>) temp;

        PageResultDTO<MangerOrderDto> pageResultDTO = new PageResultDTO<>(
                p.getTotal(),
                p.getResult()
        );
//        查询订单的菜品
        for (MangerOrderDto mangerOrderDto : pageResultDTO.getRows()) {
            mangerOrderDto.setDishesDtos(orderMapper.selectDishesByOrderIds(mangerOrderDto.getOrderId()));
        }
        return pageResultDTO;
    }

    //    获取所有未接单
    @Override
    public PageResultDTO<MangerOrderDto> allNotFinish(Integer pageNum, Integer pageSize) {
        log.info("获取所有未接单");
//        分页插件
        PageHelper.startPage(pageNum, pageSize);
        List<MangerOrderDto> temp = orderMapper.allNotFinish();

        Page<MangerOrderDto> p = (Page<MangerOrderDto>) temp;
        PageResultDTO<MangerOrderDto> pageResultDTO = new PageResultDTO<>(
                p.getTotal(),
                p.getResult()
        );
//        return orderMapper.allNotFinish();
        for (MangerOrderDto mangerOrderDto : pageResultDTO.getRows()) {
            mangerOrderDto.setDishesDtos(orderMapper.selectDishesByOrderIds(mangerOrderDto.getOrderId()));
        }
        return pageResultDTO;
    }

    @Override
    public PageResultDTO<MangerOrderDto> allInProgress(Integer pageNum, Integer pageSize) {
        log.info("获取所有进行中订单");
//        分页
        PageHelper.startPage(pageNum, pageSize);
        List<MangerOrderDto> temp = orderMapper.allInProgress();

        Page<MangerOrderDto> p = (Page<MangerOrderDto>) temp;
        PageResultDTO<MangerOrderDto> pageResultDTO = new PageResultDTO<>(
                p.getTotal(),
                p.getResult()
        );
        for (MangerOrderDto mangerOrderDto : pageResultDTO.getRows()) {
            mangerOrderDto.setDishesDtos(orderMapper.selectDishesByOrderIds(mangerOrderDto.getOrderId()));
        }
        return pageResultDTO;
    }

    //    获取所有进行中订单
    @Override
    public PageResultDTO<MangerOrderDto> allFinished(Integer pageNum, Integer pageSize) {
        log.info("获取所有完成订单");
        PageHelper.startPage(pageNum, pageSize);
        List<MangerOrderDto> temp = orderMapper.allFinished();

        Page<MangerOrderDto> p = (Page<MangerOrderDto>) temp;
        PageResultDTO<MangerOrderDto> pageResultDTO = new PageResultDTO<>(
                p.getTotal(),
                p.getResult()
        );
        for (MangerOrderDto mangerOrderDto : pageResultDTO.getRows()) {
            mangerOrderDto.setDishesDtos(orderMapper.selectDishesByOrderIds(mangerOrderDto.getOrderId()));
        }
        return pageResultDTO;
    }

    //    接单
    @Override
    public Result acceptOrder(String orderId) {
        log.info("接单");
        // 直接原子更新，不用先查状态！
        int flag = orderMapper.acceptOrder(orderId);
        if (flag == 1) {
            return Result.success("接单成功");
        } else {
            log.info("接单失败，订单已被接单或状态不对");
            return Result.error("接单失败，订单已被接单或状态不对");
        }
    }

    //    拒单
    @Override
    public Result rejectOrder(String orderId) {
        log.info("拒单");
        // 直接原子更新，不用先查状态！
        int flag = orderMapper.rejectOrder(orderId);
        if (flag == 1) {
            MangerOrderDto mangerOrderDto = orderMapper.queryOrderById(orderId);
            if (mangerOrderDto != null) {
//            查询订单的菜品
                mangerOrderDto.setDishesDtos(orderMapper.selectDishesByOrderIds(orderId));
//            然后减销量
                for (OrderDishesDto orderDishesDto : mangerOrderDto.getDishesDtos()) {//遍历订单的菜品
                    DishesSales dishesSales = new DishesSales();
                    dishesSales.setName(orderDishesDto.getDishName());
                    dishesSales.setSales(orderDishesDto.getDishNum());
                    dishesSales.setDishId(orderDishesDto.getDishId());
//                    查询总计销量
                    Integer sales = orderMapper.selectSalesByDishName(orderDishesDto.getDishId());
//                    减去销量
                    dishesSales.setSales(sales - orderDishesDto.getDishNum());
//                    更新
                    orderMapper.updateSales(dishesSales);
                }
            }
//            扩充退款逻辑
            return Result.success("拒绝接单成功");
        } else {
            log.info("拒绝失败，订单已被接单或者用户取消或状态不对");
            return Result.error("拒绝失败，订单已被接单或者用户取消或状态不对");
        }
    }

    //    完成订单
    @Override
    public Result finishOrder(String orderId) {
        log.info("完成订单");
        // 直接原子更新，不用先查状态！
        int flag = orderMapper.finishOrder(orderId);
        if (flag == 1) {
            return Result.success("完成订单成功");
        } else {
            log.info("完成失败,订单已经被修改或者状态不对");
            return Result.error("完成失败,订单已经被修改或者状态不对");
        }
    }

    //    根据订单id查询订单
    @Override
    public MangerOrderDto queryOrderById(String orderId) {
        log.info("根据订单id查询订单");
//        首先查询订单简略 信息
        MangerOrderDto mangerOrderDto = orderMapper.queryOrderById(orderId);
        if (mangerOrderDto != null) {
//            查询订单的菜品
            mangerOrderDto.setDishesDtos(orderMapper.selectDishesByOrderIds(orderId));
//            其次查询订单的详细信息
//            mangerOrderDto.setDishesDtos(orderMapper.selectDishesByOrderIds(mangerOrderDto.getOrderId()));
            mangerOrderDto.setDishesDtos(orderMapper.selectDishesByOrderIds(orderId));
            return mangerOrderDto;
        } else {
            return null;
        }
    }

    //    统计当日营业额
    @Override
    public BigDecimal queryTodayTurnover() {
        log.info("统计当日营业额");
        LocalDateTime start = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime end = start.plusDays(1);
        return orderMapper.queryTodayTurnover(start, end);
    }

    //    统计总营业额
    @Override
    public BigDecimal queryAllTurnover() {
        log.info("统计总营业额");
        return orderMapper.queryAllTurnover();
    }

    //    清空未支付订单
    @Override
    @Transactional
    public void clearNotPayOrder() {
//        首先查询未支付订单
        List<MangerOrderDto> mangerOrderDtos = orderMapper.allNotPay();
//        其次删除未支付的订单的详情菜品
        for (MangerOrderDto mangerOrderDto : mangerOrderDtos) {
//            查询订单的菜品
            mangerOrderDto.setDishesDtos(orderMapper.selectDishesByOrderIds(mangerOrderDto.getOrderId()));
//            然后减销量
            for (OrderDishesDto orderDishesDto : mangerOrderDto.getDishesDtos()) {
                DishesSales dishesSales = new DishesSales();
                dishesSales.setName(orderDishesDto.getDishName());
                dishesSales.setSales(orderDishesDto.getDishNum());
                dishesSales.setDishId(orderDishesDto.getDishId());
//                    查询总计销量
                Integer sales = orderMapper.selectSalesByDishName(orderDishesDto.getDishId());
//                    减去销量
                dishesSales.setSales(sales - orderDishesDto.getDishNum());
//                    更新
                orderMapper.updateSales(dishesSales);
//                然后根据订单id删除菜品
            }
            orderMapper.deleteNotPayOrderDishes(mangerOrderDto.getOrderId());
        }
//        最后删除未支付订单
        orderMapper.clearNotPayOrder();
    }

//    退单订单
//    退单订单
@Override
@Transactional
public Result serviceOrder(String orderId) {
    log.info("售后退单，orderId: {}", orderId);
    // 1. 原子更新订单状态：从“已完成”变为“已退单”（需在Mapper中实现）
    int flag = orderMapper.refundOrder(orderId);
    if (flag != 1) {
        log.info("退单失败，订单状态不正确或已被修改");
        return Result.error("退单失败，订单状态不正确");
    }

    // 2. 查询订单详情，回退销量
    MangerOrderDto mangerOrderDto = orderMapper.queryOrderById(orderId);
    if (mangerOrderDto != null) {
        mangerOrderDto.setDishesDtos(orderMapper.selectDishesByOrderIds(orderId));
        for (OrderDishesDto orderDishesDto : mangerOrderDto.getDishesDtos()) {
            // 查询当前总销量
            Integer currentSales = orderMapper.selectSalesByDishName(orderDishesDto.getDishId());
            int newSales = currentSales - orderDishesDto.getDishNum();
            // 构造更新对象
            DishesSales dishesSales = new DishesSales();
            dishesSales.setDishId(orderDishesDto.getDishId());
            dishesSales.setName(orderDishesDto.getDishName());
            dishesSales.setSales(newSales);
            orderMapper.updateSales(dishesSales);
        }
    }
    return Result.success("退单成功，销量已回退");
}

//    数据统计  导出excel
    @Override
    public void getExcel(HttpServletResponse response) {
        log.info("数据统计");
        //   查询数据库
//        查询当日营业额，总营业额
        BigDecimal todayTurnover = orderMapper.queryTodayTurnover(LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).withNano(0)
                ,LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).withNano(0).plusDays(1));
        BigDecimal allTurnover = orderMapper.queryAllTurnover();
//        查询所有订单
        List<MangerOrderDto> mangerOrderDtos = orderMapper.allOrder();

        //   写入excel
        InputStream in = this.getClass().getClassLoader().getResourceAsStream("static/OrderImport.xlsx");
        try {
            XSSFWorkbook workbook = new XSSFWorkbook(in);
            // 1. 注意大小写：Excel默认是 "Sheet1"（首字母大写），建议改成 getSheetAt(0) 更安全
            XSSFSheet sheet = workbook.getSheetAt(0);
            if (sheet == null) {
                sheet = workbook.createSheet("Sheet1");
            }

            // --- 辅助方法：获取或创建行（避免行不存在返回null） ---
            java.util.function.BiFunction<XSSFSheet, Integer, XSSFRow> getOrCreateRow = (s, r) -> {
                XSSFRow row = s.getRow(r);
                return row != null ? row : s.createRow(r);
            };

            // --- 写入固定位置（第1行）---
            XSSFRow row1 = getOrCreateRow.apply(sheet, 1);
            row1.getCell(1, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK).setCellValue(todayTurnover.doubleValue());
            row1.getCell(3, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK).setCellValue(allTurnover.doubleValue());

            // --- 循环写入数据（从第4行开始）---
            for (int i = 0; i < mangerOrderDtos.size(); i++) {
                int rowIndex = i + 4;
                XSSFRow row = getOrCreateRow.apply(sheet, rowIndex); // 确保行存在

                // 获取单元格时指定策略：没有就创建（确保不为null）
                row.getCell(0, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK).setCellValue(mangerOrderDtos.get(i).getNickName());
                row.getCell(1, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK).setCellValue(mangerOrderDtos.get(i).getOrderId());
                row.getCell(2, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK).setCellValue(mangerOrderDtos.get(i).getOrderTime());
                row.getCell(3, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK).setCellValue(mangerOrderDtos.get(i).getTotalPrice().doubleValue());

                // 状态转换
                String statusText;
                switch (mangerOrderDtos.get(i).getStatus()) {
                    case "0": statusText = "未支付"; break;
                    case "1": statusText = "未接单"; break;
                    case "5": statusText = "进行中"; break;
                    case "3": statusText = "完成"; break;
                    case "4": statusText = "客户取消"; break;
                    default: statusText = "未知状态"; break;
                }
                row.getCell(4, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK).setCellValue(statusText);
                row.getCell(5, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK).setCellValue(mangerOrderDtos.get(i).getRemark());
            }

            // 输出到浏览器
            ServletOutputStream out = response.getOutputStream();
            workbook.write(out);
            out.close();
            workbook.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}














