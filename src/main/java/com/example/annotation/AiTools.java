package com.example.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

//  此注解用于主动调用api我想过，类似于代理功能，我也曾经想过自己设计架构，在后端需要的api加自定义注解，注解的值是这个方法的功能以及需要的参数。
//  启动spring时候会扫描注解加入容器中，用户问问题时候大模型根据用户回答和容器内容给出json格式对象，如果问题模棱两可，
//  不确定就给出Exception异常字段，检测到异常字段就抛出错误让用户修正。
//  正常可识别的话，从json对象解析出来函数名称参数，用反射调用，
//  设置flog每次调用失败重新生成，3次则抛出异常中断程序，防止雪崩，成功则client客户对象发送前段，前段也监听
//  方法
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface AiTools {

    /**
     * 方法的功能描述(必填)
     * 用于大模型理解这个方法能做什么
     */
    String description();

    /**
     * 参数描述(JSON格式或数组)
     * 告诉大模型每个参数的含义和类型
     * 例如: [{"name":"id","type":"Integer","desc":"菜品ID"}]
     */
    String[] params() default {};

    /**
     * 返回值类型描述
     * 帮助大模型理解返回结果的含义
     */
    String returnType() default "";

    /**
     * 分类标签(可选)
     * 用于快速筛选,如: "菜品查询"、"订单管理"
     */
    String category() default "";

    /**
     * 是否需要确认
     * true: 执行前需要用户确认(适用于删除等危险操作)
     */
    boolean requireConfirm() default false;
}

