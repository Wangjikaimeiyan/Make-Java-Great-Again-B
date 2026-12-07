package com.example.tools.Result;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class DishInfo {

    @JsonPropertyDescription("菜品ID")
    private int id;
    @JsonPropertyDescription("菜品名称")
    private String name;
    @JsonPropertyDescription("菜品价格")
    private BigDecimal price;
    @JsonPropertyDescription("菜品详情")
    private String detail;
    @JsonPropertyDescription("菜品分类,1234川·湘·鲁·主食")
    private int category;/*分类1234川·湘·鲁·主食*/
    @JsonPropertyDescription("菜品销量")
    private int sales;

}
