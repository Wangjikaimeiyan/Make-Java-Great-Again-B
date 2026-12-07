package com.example.tools;

import com.example.Mapper.Manage.ChuanMapper;
import com.example.Pojo.Dish;
import com.example.Service.Manage.ChuanService;
import com.example.tools.Result.DishInfo;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

// Calling
@Component
@RequiredArgsConstructor // 作用：自动生成构造函数
public class DishTools {
    @Autowired
    private ChuanMapper chuanMapper;

    @Tool(description = "查询所有菜品")
    public List<DishInfo> getAllDishes() {
        List<Dish> dishes = chuanMapper.searchAllDishes();
//        拷贝
        // 遍历拷贝
        List<DishInfo> dishInfos = new ArrayList<>();
        for (Dish dish : dishes) {
            DishInfo dishInfo = new DishInfo();
            BeanUtils.copyProperties(dish, dishInfo);
            dishInfos.add(dishInfo);
        }
        return dishInfos;
    }

}
