package com.example.managementsystem.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {
    
    @GetMapping("/test")
    public String test() {
        return "✅ 8083端口应用运行正常！时间戳：" + System.currentTimeMillis();
    }
}