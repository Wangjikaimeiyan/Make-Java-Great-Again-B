package com.example;

import jdk.jfr.Enabled;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.ServletComponentScan;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

import java.io.File;
import java.io.IOException;

@SpringBootApplication
@ServletComponentScan
//配置绑定
@EnableConfigurationProperties
//开启缓存注解
@EnableCaching
//开启定时任务
@EnableScheduling
public class DiningManageApplication {

	public static void main(String[] args) {
//		String batPath = "D:"+ File.separator +"work-develop-app"+ File.separator +"redis"+ File.separator +"Redis-x64-3.2.100"+ File.separator +"一键启动.bat";
//		try {
//			Runtime.getRuntime().exec(batPath);
//			System.out.println("redis启动成功");
//		} catch (IOException e) {
//			throw new RuntimeException(e);
//		}
		SpringApplication.run(DiningManageApplication.class, args);
		System.out.println("启动成功");
	}

}
