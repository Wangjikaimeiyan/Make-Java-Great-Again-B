package com.example.Pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderDishesDto {
    private Integer DishId;//菜品id
    private String DishName;
    private Integer DishNum;
    private String Url;
    private BigDecimal Price;
}
