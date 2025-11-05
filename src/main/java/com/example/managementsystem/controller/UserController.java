package com.example.managementsystem.controller;

import java.util.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import com.example.managementsystem.model.*;
import com.example.managementsystem.dao.*;

@RestController
public class UserController {
    @Autowired
    UserMapper userMapper;

    @PostMapping("/user/getUserList")
    public Map<String, Object> getUserList(HttpServletResponse response, HttpServletRequest request) {
        // 移除登录检查，允许未登录用户访问
        Map<String, Object> data = new HashMap<>();
        
        String keyword = request.getParameter("keyword");
        String page = request.getParameter("page");
        String size = request.getParameter("size");
        
        List<User> list = userMapper.getUserList(keyword, page, size);
        int total = userMapper.getUserCount(keyword);
        
        if (list == null) {
            data.put("status", 2);
            data.put("message", "获取用户列表失败");
        } else {
            data.put("status", 1);
            data.put("list", list);
            data.put("total", total);
        }
        return data;
    }

    @PostMapping("/user/insertUser")
    public Map<String, Object> insertUser(HttpServletResponse response, HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        Map<String, Object> data = new HashMap<>();
        
        if (session == null || session.getAttribute("userId") == null) {
            data.put("status", 2);
            data.put("message", "请先登录");
            return data;
        }
        
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String email = request.getParameter("email");
        String nickname = request.getParameter("fullName") != null ? request.getParameter("fullName") : request.getParameter("nickname");
        String phone = request.getParameter("phone");
        String role = request.getParameter("role");
        String avatar = "";
        
        int status = userMapper.insertUser(username, password, nickname, phone, email, avatar, role);
        
        if (status == -1) {
            data.put("status", 2);
            data.put("message", "添加用户失败");
        } else {
            data.put("status", 1);
            data.put("message", "添加用户成功");
        }
        return data;
    }

    @PostMapping("/user/updateUser")
    public Map<String, Object> updateUser(@RequestBody Map<String, Object> requestBody, HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        Map<String, Object> data = new HashMap<>();
        
        if (session == null || session.getAttribute("userId") == null) {
            data.put("status", 2);
            data.put("message", "请先登录");
            return data;
        }
        
        try {
            Integer id = (Integer) requestBody.get("id");
            String email = (String) requestBody.get("email");
            String nickname = (String) requestBody.get("nickname");
            String phone = (String) requestBody.get("phone");
            String password = (String) requestBody.get("password") != null ? (String) requestBody.get("password") : "";
            String avatar = (String) requestBody.get("avatar") != null ? (String) requestBody.get("avatar") : "";
            
            int status = userMapper.updateUser(id, nickname, phone, email, avatar, password);
        
            if (status == -1) {
                data.put("status", 2);
                data.put("message", "更新用户失败");
            } else {
                data.put("status", 1);
                data.put("message", "更新用户成功");
            }
        } catch (Exception e) {
            data.put("status", 2);
            data.put("message", "更新失败: " + e.getMessage());
            e.printStackTrace();
        }
        return data;
    }

    @PostMapping("/user/deleteUser")
    public Map<String, Object> deleteUser(HttpServletResponse response, HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        Map<String, Object> data = new HashMap<>();
        
        if (session == null || session.getAttribute("userId") == null) {
            data.put("status", 2);
            data.put("message", "请先登录");
            return data;
        }
        
        String idStr = request.getParameter("id");
        int id = Integer.parseInt(idStr);
        int status = userMapper.deleteUser(id);
        
        if (status == -1) {
            data.put("status", 2);
            data.put("message", "删除用户失败");
        } else {
            data.put("status", 1);
            data.put("message", "删除用户成功");
        }
        return data;
    }
    
    // 添加获取单个用户信息的方法
    @PostMapping("/user/getUser")
    public Map<String, Object> getUser(HttpServletResponse response, HttpServletRequest request) {
        Map<String, Object> data = new HashMap<>();
        String idStr = request.getParameter("id");
        
        if (idStr == null || idStr.isEmpty()) {
            data.put("status", 2);
            data.put("message", "用户ID不能为空");
            return data;
        }
        
        int id = Integer.parseInt(idStr);
        List<User> users = userMapper.getUserList(null, null, null);
        User user = users.stream().filter(u -> u.getId() == id).findFirst().orElse(null);
        
        if (user == null) {
            data.put("status", 2);
            data.put("message", "用户不存在");
        } else {
            data.put("status", 1);
            data.put("data", user);
        }
        return data;
    }

    @PostMapping("/user/getProfile")
    public Map<String, Object> getProfile(HttpServletResponse response, HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        Map<String, Object> data = new HashMap<>();
        
        if (session == null || session.getAttribute("userId") == null) {
            data.put("status", 2);
            data.put("message", "请先登录");
            return data;
        }
        
        int userId = (int) session.getAttribute("userId");
        String username = (String) session.getAttribute("username");
        
        // 这里简化处理，实际应该从数据库获取完整用户信息
        User user = new User();
        user.setId(userId);
        user.setUsername(username);
        user.setEmail("user@example.com");
        user.setNickname("示例用户"); // 使用setNickname而不是setFullName
        user.setPhone("13800138000");
        user.setRole("user");
        
        data.put("status", 1);
        data.put("user", user);
        return data;
    }

    @PostMapping("/user/updateProfile")
    public Map<String, Object> updateProfile(HttpServletResponse response, HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        Map<String, Object> data = new HashMap<>();
        
        if (session == null || session.getAttribute("userId") == null) {
            data.put("status", 2);
            data.put("message", "请先登录");
            return data;
        }
        
        int userId = (int) session.getAttribute("userId");
        String email = request.getParameter("email");
        String nickname = request.getParameter("fullName") != null ? request.getParameter("fullName") : request.getParameter("nickname");
        String phone = request.getParameter("phone");
        String password = request.getParameter("password");
        String avatar = "";
        
        int status = userMapper.updateUser(userId, nickname, phone, email, avatar, password);
        
        if (status == -1) {
            data.put("status", 2);
            data.put("message", "更新个人信息失败");
        } else {
            data.put("status", 1);
            data.put("message", "更新个人信息成功");
        }
        return data;
    }
}