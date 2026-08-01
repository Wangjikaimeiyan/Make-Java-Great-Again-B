package com.example.Service.WxApp.Impl;

import com.alibaba.fastjson.JSON;
import com.example.Mapper.WxApp.WxOrderMapper;
import com.example.Pojo.*;
import com.example.Service.WxApp.AlldishesService;
import com.example.Service.WxApp.WxOrder;
import com.example.WebSocket.WebSocketServer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
@Slf4j
public class WxOrderImpl implements WxOrder {
    @Autowired
    private AlldishesService alldishesService;
    @Autowired
    private WxOrderMapper wxOrderMapper;
    @Autowired
    private WebSocketServer webSocketServer;
    @Override
    @Transactional//事务
    public Result order(OrderSubmitDTO dto) {
//        解析订单信息
        log.info("解析订单信息");
        String openid = dto.getOpenid();// 用户openid
        String remark = dto.getRemark();// 订单备注
        Map<String, Integer> dishidCounts = dto.getDishidCounts();// 菜品id和数量
//        生成UUID
        String orderId = UUID.randomUUID().toString();
//        接下来分为两步，1计算详情2生成订单
//        首先解析dishidCounts,定义一个集合，用于存储详情
        ArrayList<OrderDetails> details = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : dishidCounts.entrySet()) {
            OrderDetails orderDetails = new OrderDetails();// 创建订单详情对象
            orderDetails.setOrderId(orderId);// 订单id
            String dishid = entry.getKey();// 菜品id
            orderDetails.setDishId(Integer.parseInt(dishid));// 菜品id
            Integer count = entry.getValue();// 数量
            orderDetails.setNum(count);// 数量
//          获取菜的单价,根据菜品id查询
            Dish dish = alldishesService.searchDishById(Integer.parseInt(dishid));// 获取菜的全部信息
            if(dish == null){
//                手动回滚事务
                TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                return Result.error("菜品不存在");
            }
            BigDecimal price = dish.getPrice();// 单价
            orderDetails.setPrice(price);// 单价
            BigDecimal subtotal = price.multiply(new BigDecimal(count));// 小计
            orderDetails.setSubtotal(subtotal);// 小计
            orderDetails.setDishName(dish.getName());// 菜品名称
            orderDetails.setDishImg(dish.getImage());// 菜品图片
            log.info("菜品id:{}，数量:{},价格{}", dishid, count, price);
//            更新销量
            wxOrderMapper.updateSales(dishid, count);
            //        将orderDetails添加到集合中
            details.add(orderDetails);
        }
//      生成订单
        log.info("生成订单");
        Orders order = new Orders();
        order.setOrderId(orderId); // 设置UUID
        order.setUserId(openid); // 用户id
        order.setAllPrice(details.stream().map(OrderDetails::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add));// 订单总价
        order.setStatus(0);// 订单状态0待支付
        order.setCreateTime(java.time.LocalDateTime.now());
        order.setRemark(remark);
//        插入订单，插入订单详情
        log.info("插入订单");
        wxOrderMapper.insertOrder(order);
        log.info("插入订单详情");
        wxOrderMapper.insertOrderDetails(details);
        //         TODO：订单支付成功，发送消息给管理员 有新用户订单，注意查收订单  JSON{type,orderId,content}
        Map map = new HashMap<>();
        map.put("type", "1");//1,订单支付成功,2,客户催单,3,订单取消
        map.put("orderId", orderId);
        map.put("content", "新订单，注意查收订单");
        webSocketServer.sendToAllClient(JSON.toJSONString(map));
        return Result.success();
    }

//    查找未接单代码，根据用户openId
    @Override
    public Result getUnPayOrder(String openId) {
        log.info("查找未接单订单，根据用户openId");
//        首先查找大体订单
        ArrayList<UserOrderDto> userOrderDtos = wxOrderMapper.getUnPayOrder(openId);
//        第二部查找订单详情，菜品详情
        for (UserOrderDto userOrderDto : userOrderDtos) {
            ArrayList<OrderDishesDto> dishesDtos = wxOrderMapper.getOrderDishes(userOrderDto.getOrderId());
            userOrderDto.setDishesDtos(dishesDtos);
        }
        return Result.success(userOrderDtos);
    }

//    查找已支付订单
    @Override
    public Result getPayOrder(String openId) {
        log.info("查找未接单订单（已支付），根据用户 openId: {}", openId);

        // 第一步：查询该用户所有“已支付、未接单”的订单（状态为 1）
        ArrayList<UserOrderDto> userOrderDtos = wxOrderMapper.getPayOrder(openId);

        // 第二步：遍历每个订单，查询对应的菜品列表并填入
        for (UserOrderDto userOrderDto : userOrderDtos) {
            ArrayList<OrderDishesDto> dishesDtos = wxOrderMapper.getOrderDishes(userOrderDto.getOrderId());
            userOrderDto.setDishesDtos(dishesDtos);
        }

        return Result.success(userOrderDtos);
    }

    @Override
    public Result getProcessingOrder(String openId) {
        log.info("查找进行中订单，根据用户 openId: {}", openId);
        // 第一步：查询状态为 5 的订单
        ArrayList<UserOrderDto> userOrderDtos = wxOrderMapper.getProcessingOrder(openId);
        // 第二步：填充菜品列表
        for (UserOrderDto userOrderDto : userOrderDtos) {
            ArrayList<OrderDishesDto> dishesDtos = wxOrderMapper.getOrderDishes(userOrderDto.getOrderId());
            userOrderDto.setDishesDtos(dishesDtos);
        }
        return Result.success(userOrderDtos);
    }

    @Override
    public Result getFinishOrder(String openId) {
        log.info("查找已完成/已取消订单，根据用户 openId: {}", openId);
        ArrayList<UserOrderDto> userOrderDtos = wxOrderMapper.getFinishOrder(openId);
        for (UserOrderDto userOrderDto : userOrderDtos) {
            ArrayList<OrderDishesDto> dishesDtos = wxOrderMapper.getOrderDishes(userOrderDto.getOrderId());
            userOrderDto.setDishesDtos(dishesDtos);
        }
        return Result.success(userOrderDtos);
    }

//    用户支付
    @Override
    public Result toPay(String orderId) {
        log.info("用户支付");
        LocalDateTime payTime = java.time.LocalDateTime.now();
        Integer temp = wxOrderMapper.payOrderById(orderId,payTime);
        if (temp == 1){
//            查询status
            Integer status = wxOrderMapper.getOrderStatue(orderId);
            if (status == 1){
                log.info("支付成功");
                return Result.success("支付成功");
            } else {
                log.info("支付失败,已经进入判断");
                return Result.error("支付失败1");
            }
        } else {
            log.info("支付失败");
            return Result.error("支付失败2");
        }
    }

//    取消订单
    @Override
    public Result cancelOrder(String orderId) {
        log.info("客户取消订单");
        // 直接原子更新，不用先查状态！
        int flag = wxOrderMapper.rejectOrder(orderId);
        if (flag == 1) {
//            首先查询订单的菜品 OrderSubmitDTO
            MangerOrderDto mangerOrderDto = wxOrderMapper.queryOrderById(orderId);
            if (mangerOrderDto != null) {
//            查询订单的菜品
                mangerOrderDto.setDishesDtos(wxOrderMapper.selectDishesByOrderIds(orderId));
//            然后减销量
                for (OrderDishesDto orderDishesDto : mangerOrderDto.getDishesDtos()) {//遍历订单的菜品
                    DishesSales dishesSales = new DishesSales();
                    dishesSales.setName(orderDishesDto.getDishName());
                    dishesSales.setSales(orderDishesDto.getDishNum());
                    dishesSales.setDishId(orderDishesDto.getDishId());
//                    查询总计销量
                    Integer  sales = wxOrderMapper.selectSalesByDishName(orderDishesDto.getDishId());
//                    减去销量
                    dishesSales.setSales(sales - orderDishesDto.getDishNum());
//                    更新
                    wxOrderMapper.turnAroundSales(dishesSales);
                }
            }
//            扩充退款逻辑
            return Result.success("拒绝接单成功");
        } else {
            log.info("拒绝失败，订单已被接单或者用户取消或状态不对");
            return Result.error("拒绝失败，订单已被接单或者用户取消或状态不对");
        }
    }
}
