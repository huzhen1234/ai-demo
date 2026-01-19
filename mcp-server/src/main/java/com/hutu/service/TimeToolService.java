package com.hutu.service;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@Service  // 添加 @Service 注解，让 Spring 管理这个 Bean
public class TimeToolService {
    
    @Tool(description = "获取当前时间")
    public String getTime() {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return now.format(formatter);
    }


    @Tool(description = "根据时区ID获取当前时间")
    public String getCurrentTimeByZoneId(String cityName, String zoneId) {
        try {
            // 将字符串转换为 ZoneId 对象
            ZoneId zone = ZoneId.of(zoneId);
            // 获取指定时区的当前时间
            LocalDateTime now = LocalDateTime.now(zone);
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            return now.format(formatter);
        } catch (Exception e) {
            return "无效的时区ID: " + zoneId + ", 请提供有效的时区ID，例如：Asia/Shanghai";
        }
    }



}