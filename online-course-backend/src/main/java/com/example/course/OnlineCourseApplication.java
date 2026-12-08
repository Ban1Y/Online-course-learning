package com.example.course;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 在线课程学习系统 - 启动类
 *
 * 启动前请先执行 src/main/resources/db/schema.sql 与 data.sql 初始化数据库。
 */
@SpringBootApplication
@MapperScan("com.example.course.mapper")
public class OnlineCourseApplication {

    public static void main(String[] args) {
        SpringApplication.run(OnlineCourseApplication.class, args);
        System.out.println("""

                ========================================================
                  在线课程学习系统后端启动成功
                  接口文档: http://localhost:8080/swagger-ui.html
                  健康检查: http://localhost:8080/api/ping
                ========================================================
                """);
    }
}
