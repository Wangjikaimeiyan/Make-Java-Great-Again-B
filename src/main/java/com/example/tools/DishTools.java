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

import java.math.BigDecimal;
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

    @Tool(description = "根据id菜品")
    public DishInfo getDishById(Integer id) {
        Dish dish = chuanMapper.searchDish(id);
        DishInfo dishInfo = new DishInfo();
        BeanUtils.copyProperties(dish, dishInfo);
        return dishInfo;
    }

//    修改菜品价格
    @Tool(description = "需要先验证身份,修改指定id菜品价格,同时用户需要输入账号密码验证，如果没有账号密码不通过，如果菜品没有的话要说不存在")
    public void updateDishPrice(Integer id, BigDecimal price) {
        chuanMapper.updateDishPrice(id, price);
    }

}
