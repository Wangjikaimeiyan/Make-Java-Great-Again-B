package com.example.Controller.WxApp;

import com.alibaba.fastjson.JSON;
import com.example.Pojo.OrderSubmitDTO;
import com.example.Pojo.Result;
import com.example.Service.Manage.StatueService;
import com.example.Service.WxApp.WxOrder;
import com.example.Utils.JwtUtils;
import com.example.WebSocket.WebSocketServer;
import io.jsonwebtoken.Claims;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

//微信订单管理接口
@Tag(name = "微信订单管理接口")
@RestController
@RequestMapping("/WxUser")
@Slf4j
public class WxOrderController {
    @Autowired
    private WxOrder wxOrder;
    @Autowired
    private StatueService statueService;
    @Autowired
    private WebSocketServer webSocketServer;

    //    下单逻辑
    @PostMapping("/Order")
    @Tag(name = "下单逻辑")
//    public Result order(String openid, String remark, Map<Integer, Integer> dishidCounts){
    public Result order(@RequestBody OrderSubmitDTO dto, HttpServletRequest request) {
        log.info("下单");
//        校验店铺营业状态
        Integer shopstatue = statueService.getShopStatue();
        if (shopstatue == null || shopstatue != 1) {
            return Result.error("店铺已打烊");
        }
        if (dto.getRemark() == null || dto.getRemark().isEmpty()) {
            dto.setRemark("无");
        }
        String token = request.getHeader("token");
        String openid;
        try {
            Claims claims = JwtUtils.parseJWT(token);
            openid = claims.get("openid", String.class);
            log.info("openid:{}", openid);
            if (openid == null || openid.isEmpty()) {
                return Result.error("无效凭证");
            }
            dto.setOpenid(openid);
        } catch (Exception e) {
            return Result.error("登录过期或者无效凭证");
        }
        log.info("{}{}{}", dto.getOpenid(), dto.getRemark(), dto.getDishidCounts());
//        调用Service层下单逻辑
        return (wxOrder.order(dto));
    }

    //    订单查询逻辑
//    查询未接单订单，根据用户 id
//    getUnPayOrder
    @GetMapping("/getUnPayOrder")
    @Tag(name = "查询未支付订单，根据用户 openId")
    public Result getUnPayOrder(@RequestHeader("token") String token) {
        // 1. 解析 JWT 令牌，获取负载内容
        Claims claims = JwtUtils.parseJWT(token);
        // 2. 从负载中取出登录时存入的 openid
        String openId = claims.get("openid", String.class);
        log.info("查询未支付订单，用户 openId: {}", openId);

        try {
            Result result = wxOrder.getUnPayOrder(openId);
            return result;
        } catch (Exception e) {
            return Result.error("服务器出现故障,查询失败");
        }
    }

    //    获取已支付订单
    @GetMapping("/getPayOrder")
    @Tag(name = "查询已支付订单，根据用户 openId")
    public Result getPayOrder(@RequestHeader("token") String token) {
        Claims claims = JwtUtils.parseJWT(token);
        String openId = claims.get("openid", String.class);
        log.info("查询已支付订单，用户 openId: {}", openId);
        try {
            return wxOrder.getPayOrder(openId);
        } catch (Exception e) {
            log.error("查询已支付订单失败", e);
            return Result.error("服务器出现故障,查询失败");
        }
    }

    //    进行中
    @GetMapping("/getProcessingOrder")
    @Tag(name = "查询进行中订单，根据用户 openId")
    public Result getProcessingOrder(@RequestHeader("token") String token) {
        Claims claims = JwtUtils.parseJWT(token);
        String openId = claims.get("openid", String.class);
        log.info("查询进行中订单，用户 openId: {}", openId);
        try {
            return wxOrder.getProcessingOrder(openId);
        } catch (Exception e) {
            log.error("查询进行中订单失败", e);
            return Result.error("服务器出现故障,查询失败");
        }
    }

//    已完成已取消
    @GetMapping("/getFinishOrder")
    @Tag(name = "查询已完成/已取消订单，根据用户 openId")
    public Result getFinishOrder(@RequestHeader("token") String token) {
        Claims claims = JwtUtils.parseJWT(token);
        String openId = claims.get("openid", String.class);
        log.info("查询已完成/已取消订单，用户 openId: {}", openId);
        try {
            return wxOrder.getFinishOrder(openId);
        } catch (Exception e) {
            log.error("查询已完成/已取消订单失败", e);
            return Result.error("服务器出现故障,查询失败");
        }
    }
//    用户支付接口
//    request({
//        url: "/WxUser/toPay",
//                method: "POST",
//                data: {
//            orderId: orderId
//        }
    @PostMapping("/toPay")
    @Tag(name = "用户支付接口")
    public Result toPay(@RequestBody String orderId) {
        log.info("用户支付接口{}", orderId);
        Result result = wxOrder.toPay(orderId);
//        TODO：订单支付成功，发送消息给管理员 type 1 订单支付成功 2 订单取消成功  order Id 订单id content 订单内容
        if (result.getCode() == 1) {
            log.info("订单支付成功，发送消息给管理员");
            Map<String, String> map = new HashMap<>();
            map.put("type", "1");
            map.put("orderId", orderId);
            map.put("content", "用户已支付，请及时处理");
            String json = JSON.toJSONString(map);
            webSocketServer.sendToAllClient(json);
        } else {
            log.info("数据库出现问题，发送消息给管理员");
        }
        return result;
    }
//    "/WxUser/cancelOrder",
//    客户取消订单
    @PostMapping("/cancelOrder")
    @Tag(name = "取消订单接口")
    public Result cancelOrder(@RequestBody String orderId) {
        log.info("取消订单接口{}", orderId);
        Result result = wxOrder.cancelOrder(orderId);
//        TODO：订单取消成功，发送消息给管理员
        if (result.getCode() == 1) {
            log.info("订单取消成功，发送消息给管理员");
            Map<String, String> map = new HashMap<>();
            map.put("type", "2");
            map.put("orderId", orderId);
            map.put("content", "用户已取消订单");
        } else {
            log.info("数据库出现问题");
        }
        return result;
    }
}
