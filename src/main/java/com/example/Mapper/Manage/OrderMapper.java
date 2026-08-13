package com.example.Mapper.Manage;

import com.example.Pojo.DishesSales;
import com.example.Pojo.MangerOrderDto;
import com.example.Pojo.OrderDishesDto;
import com.example.Pojo.Orders;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;
import java.time.LocalDateTime;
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

    //    根据订单id查询订单的状态
    @Select("select Status from `orders` where order_id=#{orderId}")
    String selectOrderStatusById(String orderId);

    //才改成5，否则返回0
    @Update("update `orders` set Status=5 where order_id=#{orderId} AND Status='1'")
    Integer acceptOrder(String orderId);

    //    拒单
    @Update("update `orders` set Status=4 where order_id= #{orderId} AND Status='1'")
    int rejectOrder(String orderId);

    //    完成订单
    @Update("update `orders` set Status=3 where order_id= #{orderId} AND Status='5'")
    int finishOrder(String orderId);

    //根据订单id查询订单
    MangerOrderDto queryOrderById(String orderId);

    //    查询当日营业额
    BigDecimal queryTodayTurnover(LocalDateTime start, LocalDateTime end);

    //    查询总营业额
    BigDecimal queryAllTurnover();

    //    根据dishId查询销量
    @Select("select sale_count from dish_sale where dish_id=#{dishId}")
    Integer selectSalesByDishName(Integer dishId);

    //    更新销量
    @Update("update dish_sale set sale_count=#{sales} where dish_id=#{dishId}")
    void updateSales(DishesSales dishesSales);

    //    清空未支付订单
    @Delete("delete from `orders` where Status='0'")
    void clearNotPayOrder();

    //    删除未支付订单的详情
    @Delete("delete from `order_details` where order_id=#{orderId}")
    void deleteNotPayOrderDishes(String orderId);

    //    退单
    @Update("update `orders` set Status=4 where order_id= #{orderId} AND Status='3'")
    int refundOrder(String orderId);

    //    查询所有订单
    @Select("SELECT o.order_id, o.create_time AS orderTime, o.pay_time AS payTime, " +
            "o.Status, o.remark, o.user_id, o.all_price AS totalPrice, " +
            "u.nick_name AS NickName " +
            "FROM `orders` o " +
            "LEFT JOIN wx_user u ON o.user_id = u.openid")
    List<MangerOrderDto> allOrder();
}
