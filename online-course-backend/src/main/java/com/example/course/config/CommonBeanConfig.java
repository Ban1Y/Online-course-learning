package com.example.course.config;

import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 通用 Bean：密码加密器 + 时间格式
 */
@Configuration
public class CommonBeanConfig {

    /** BCrypt 密码加密器（登录时用 matches 校验） */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /** 让 LocalDateTime 输出成 "2026-12-08 15:30:00"，前端不用再转格式 */
    @Bean
    public Jackson2ObjectMapperBuilderCustomizer jacksonCustomizer() {
        DateTimeFormatter dateTime = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        DateTimeFormatter date = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        return builder -> builder
                .serializers(new com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer(dateTime))
                .serializers(new com.fasterxml.jackson.datatype.jsr310.ser.LocalDateSerializer(date))
                .deserializers(new com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer(dateTime))
                .deserializers(new com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer(date));
    }
}
