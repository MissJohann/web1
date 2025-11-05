package com.example.managementsystem.controller;

import java.io.IOException;
import java.util.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import com.example.managementsystem.model.*;
import com.example.managementsystem.dao.*;

@RestController
public class LoginController {
    @Autowired
    UserMapper userMapper;

    @PostMapping("/login")
    public Map<String, Object> login(HttpServletResponse response, HttpServletRequest request) {
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        
        System.out.println("username=" + username);
        System.out.println("password=" + password);
        
        Map<String, Object> data = new HashMap<>();
        User user = userMapper.getUserByUsernameAndPassword(username, password);
        
        if (user != null) {
            // 创建session
            HttpSession session = request.getSession();
            session.setAttribute("userId", user.getId());
            session.setAttribute("username", user.getUsername());
            session.setAttribute("role", user.getRole());
            
            data.put("status", 1);
            data.put("message", "登录成功");
            data.put("user", user);
        } else {
            data.put("status", 2);
            data.put("message", "用户名或密码错误");
        }
        return data;
    }

    @PostMapping("/logout")
    public Map<String, Object> logout(HttpServletResponse response, HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        Map<String, Object> data = new HashMap<>();
        
        if (session != null) {
            session.invalidate();
        }
        
        data.put("status", 1);
        data.put("message", "退出成功");
        return data;
    }

    @PostMapping("/checkSession")
    public Map<String, Object> checkSession(HttpServletResponse response, HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        Map<String, Object> data = new HashMap<>();
        
        if (session != null && session.getAttribute("userId") != null) {
            data.put("status", 1);
            data.put("userId", session.getAttribute("userId"));
            data.put("username", session.getAttribute("username"));
            data.put("role", session.getAttribute("role"));
        } else {
            data.put("status", 2);
            data.put("message", "未登录");
        }
        return data;
    }

    // 提供登录页面
    @GetMapping("/")
    public String home() {
        return "forward:/main.html";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "forward:/login.html";
    }
    
    // 移除重定向自身的逻辑，让Spring Boot直接处理静态资源
    // 不再需要显式映射/login.html路径
}