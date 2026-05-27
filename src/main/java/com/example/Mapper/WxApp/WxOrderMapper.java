package com.example.Mapper.WxApp;

import com.example.Pojo.*;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Mapper
public interface WxOrderMapper {
    /**
     * 插入订单
     *
     * @param order
     */
    void insertOrder(Orders order);

    void insertOrderDetails(ArrayList<OrderDetails> details);

    /**
     * 修改销量
     *
     * @param count
     */

    void updateSales(String dishId, Integer count);

    //    查询未支付订单时间排序，降序
//@Select("select order_id,create_time as orderTime,pay_time,status,remark,all_price as totalPrice from orders where status = 0 and user_id = #{openId} ")
    @Select("select order_id,create_time as orderTime,pay_time,status,remark,all_price as totalPrice from orders where status = 0 and user_id = #{openId} order by create_time desc")
    ArrayList<UserOrderDto> getUnPayOrder(String openId);

    //    查询订单的菜品
    @Select("select dish_id,dish_name,dish_img AS Url,num as dishNum,price from order_details where order_id = #{orderId}")
    ArrayList<OrderDishesDto> getOrderDishes(String orderId);

    //    查询已支付订单
    @Select("select order_id, create_time as orderTime, pay_time, status, remark, all_price as totalPrice " +
            "from orders where status = 1 and user_id = #{openId} order by create_time desc")
    ArrayList<UserOrderDto> getPayOrder(String openId);

    @Select("select order_id, create_time as orderTime, pay_time, status, remark, all_price as totalPrice " +
            "from orders where status = 5 and user_id = #{openId} order by create_time desc")
    ArrayList<UserOrderDto> getProcessingOrder(String openId);

    @Select("select order_id, create_time as orderTime, pay_time, status, remark, all_price as totalPrice " +
            "from orders where status in (3,4) and user_id = #{openId} order by create_time desc")
    ArrayList<UserOrderDto> getFinishOrder(String openId);

    //    用户支付
    @Update("update orders set status = 1,pay_time = #{payTime} where order_id = #{orderId}")
    Integer payOrderById(String orderId, LocalDateTime payTime);

    //    根据订单id查询订单状态
    @Select("select status from orders where order_id = #{orderId}")
    Integer getOrderStatue(String orderId);

    //    拒单
    @Update("update `orders` set Status=4 where order_id= #{orderId} AND Status='0'")
    int rejectOrder(String orderId);

    //根据订单id查询订单
    MangerOrderDto queryOrderById(String orderId);

    //    获取订单的菜品
    List<OrderDishesDto> selectDishesByOrderIds(String orderId);

    //    根据dishId查询销量
    @Select("select sale_count from dish_sale where dish_id=#{dishId}")
    Integer selectSalesByDishName(Integer dishId);

    //    回滚销量
    @Update("update dish_sale set sale_count=#{sales} where dish_id=#{dishId}")
    void turnAroundSales(DishesSales dishesSales);
}
