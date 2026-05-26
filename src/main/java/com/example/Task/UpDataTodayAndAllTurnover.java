package com.example.Task;


import com.example.Service.Manage.OrderService;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Slf4j
@Component
public class UpDataTodayAndAllTurnover {

    @Autowired
    private OrderService orderService;
//    @Scheduled(cron = "0 0 0 * * ?") 作用:从左到右，依次为:秒 分 时 日 月 周  定时任务
//    查询总计营业额,每隔12小时更新一次,任务启动后立即执行一次
    @Scheduled(fixedDelay = 12 * 60 * 60 * 1000)/* 12小时更新一次*/
    @CachePut(value = "Turnover", key = "'All'")
    public BigDecimal upDataTodayAndAllTurnover(){// 定时任务，12小时更新一次，启动后立即执行一次，查询总营业额
        log.info("开始更新总计营业额");
        return orderService.queryAllTurnover();
    }
//    查询当日营业额，每隔10分钟更新一次，启动后立即执行一次
    @Scheduled(fixedDelay = 10 * 60 * 1000)
    @CachePut(value = "Turnover", key = "'Today'")
    public BigDecimal upDataTodayTurnover(){// 定时任务，10分钟更新一次，启动后立即执行一次，查询当日营业额
        log.info("开始更新当日营业额");
        //        将数据存储到redis 中
        return orderService.queryTodayTurnover();
    }

//    启动后立即执行一次
//    @PostConstruct
//    public void init(){
//        log.info("定时任务启动");
//        upDataTodayAndAllTurnover();
//        upDataTodayTurnover();
//    }
}
