package com.example.course.controller;

import com.example.course.common.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Map;

/** 健康检查：前端联调前先 ping 一下确认后端起来了 */
@Tag(name = "00. 健康检查")
@RestController
@RequestMapping("/api")
public class PingController {

    @Operation(summary = "服务是否存活")
    @GetMapping("/ping")
    public Result<Map<String, Object>> ping() {
        return Result.ok(Map.of(
                "status", "UP",
                "time", LocalDateTime.now().toString()
        ));
    }
}
