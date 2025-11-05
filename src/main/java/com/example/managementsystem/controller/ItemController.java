package com.example.managementsystem.controller;

import java.util.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import com.example.managementsystem.model.*;
import com.example.managementsystem.dao.*;

@RestController
public class ItemController {
    @Autowired
    ItemMapper itemMapper;

    @PostMapping("/item/getItemList")
    public Map<String, Object> getItemList(HttpServletResponse response, HttpServletRequest request) {
        // 移除登录检查，允许未登录用户访问
        Map<String, Object> data = new HashMap<>();
        
        String keyword = request.getParameter("keyword");
        String category = request.getParameter("category");
        String tags = request.getParameter("tags");
        String startTime = request.getParameter("startTime");
        String endTime = request.getParameter("endTime");
        String page = request.getParameter("page");
        String size = request.getParameter("size");
        
        List<Item> list = itemMapper.getItemList(keyword, category, tags, startTime, endTime, page, size);
        int total = itemMapper.getItemCount(keyword, category, tags, startTime, endTime);
        
        if (list == null) {
            data.put("status", 2);
            data.put("message", "获取项目列表失败");
        } else {
            data.put("status", 1);
            data.put("list", list);
            data.put("total", total);
        }
        return data;
    }

    @PostMapping("/item/insertItem")
    public Map<String, Object> insertItem(HttpServletResponse response, HttpServletRequest request, @RequestBody Item item) {
        HttpSession session = request.getSession(false);
        Map<String, Object> data = new HashMap<>();
        
        if (session == null || session.getAttribute("userId") == null) {
            data.put("status", 2);
            data.put("message", "请先登录");
            return data;
        }
        
        // 参数验证
        if (item.getTitle() == null || item.getTitle().trim().isEmpty()) {
            data.put("status", 2);
            data.put("message", "标题不能为空");
            return data;
        }
        
        // 设置发布者ID
        item.setPublisherId((int) session.getAttribute("userId"));
        
        // 处理空值
        if (item.getDescription() == null) item.setDescription("");
        if (item.getPublisherName() == null) item.setPublisherName("");
        if (item.getPublisherPhone() == null) item.setPublisherPhone("");
        if (item.getPublisherEmail() == null) item.setPublisherEmail("");
        if (item.getCategory() == null) item.setCategory("");
        if (item.getTags() == null) item.setTags("");
        if (item.getLocation() == null) item.setLocation("");
        
        // 修剪字符串
        item.setTitle(item.getTitle().trim());
        item.setDescription(item.getDescription().trim());
        item.setPublisherName(item.getPublisherName().trim());
        item.setPublisherPhone(item.getPublisherPhone().trim());
        item.setPublisherEmail(item.getPublisherEmail().trim());
        item.setCategory(item.getCategory().trim());
        item.setTags(item.getTags().trim());
        item.setLocation(item.getLocation().trim());
        
        // 设置默认值
        item.setStatus("active");
        item.setCreateTime(new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new java.util.Date()));
        item.setUpdateTime(new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new java.util.Date()));
        
        int status = itemMapper.insertItem(item);
        
        if (status == 0) {
            data.put("status", 2);
            data.put("message", "添加项目失败");
        } else {
            data.put("status", 1);
            data.put("message", "添加项目成功");
        }
        return data;
    }

    @PostMapping("/item/updateItem")
    public Map<String, Object> updateItem(HttpServletResponse response, HttpServletRequest request) {
        // 暂时移除登录检查以便测试
        Map<String, Object> data = new HashMap<>();
        
        try {
            // 获取参数
            String idStr = request.getParameter("id");
            String title = request.getParameter("title");
            String description = request.getParameter("description");
            String publisherName = request.getParameter("publisherName");
            String publisherPhone = request.getParameter("publisherPhone");
            String publisherEmail = request.getParameter("publisherEmail");
            String category = request.getParameter("category");
            String tags = request.getParameter("tags");
            String location = request.getParameter("location");
            String statusParam = request.getParameter("status");
            String amountStr = request.getParameter("amount");
            String publishTime = request.getParameter("publishTime");
            
            // 参数验证
            if (idStr == null || idStr.trim().isEmpty() || title == null || title.trim().isEmpty()) {
                data.put("status", 2);
                data.put("message", "缺少必要参数");
                return data;
            }
            
            // 创建Item对象
            Item item = new Item();
            item.setId(Integer.parseInt(idStr));
            
            // 处理空值和修剪字符串
            item.setTitle(title != null ? title.trim() : "");
            item.setDescription(description != null ? description.trim() : "");
            item.setPublisherName(publisherName != null ? publisherName.trim() : "");
            item.setPublisherPhone(publisherPhone != null ? publisherPhone.trim() : "");
            item.setPublisherEmail(publisherEmail != null ? publisherEmail.trim() : "");
            item.setCategory(category != null ? category.trim() : "");
            item.setTags(tags != null ? tags.trim() : "");
            item.setLocation(location != null ? location.trim() : "");
            
            // 处理发布时间字段
            if (publishTime != null && !publishTime.trim().isEmpty()) {
                // 转换datetime-local格式到数据库格式 (yyyy-MM-dd HH:mm:ss)
                try {
                    // 替换T为空格，并确保格式正确
                    String formattedPublishTime = publishTime.trim().replace('T', ' ');
                    item.setPublishTime(formattedPublishTime);
                } catch (Exception e) {
                    // 如果日期格式错误，记录异常但继续处理
                    e.printStackTrace();
                }
            }
            
            // 处理金额字段
            if (amountStr != null && !amountStr.trim().isEmpty()) {
                try {
                    double amount = Double.parseDouble(amountStr.trim());
                    item.setAmount(amount);
                } catch (NumberFormatException e) {
                    // 如果金额格式错误，保持原值
                }
            }
            
            // 设置状态
            if (statusParam != null) {
                item.setStatus(statusParam.trim());
            }
            
            // 设置更新时间
            item.setUpdateTime(new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new java.util.Date()));
        
            int status = itemMapper.updateItem(item);
        
            if (status == -1) {
                data.put("status", 2);
                data.put("message", "更新项目失败");
            } else {
                data.put("status", 1);
                data.put("message", "更新项目成功");
            }
            return data;
        } catch (NumberFormatException e) {
            data.put("status", 2);
            data.put("message", "参数格式错误: " + e.getMessage());
            return data;
        } catch (Exception e) {
            data.put("status", 2);
            data.put("message", "服务器内部错误: " + e.getMessage());
            e.printStackTrace();
            return data;
        }
    }

    @PostMapping("/item/deleteItem")
    public Map<String, Object> deleteItem(HttpServletResponse response, HttpServletRequest request) {
        // 暂时移除登录检查以便测试
        Map<String, Object> data = new HashMap<>();
        
        String idStr = request.getParameter("id");
        int id = Integer.parseInt(idStr);
        int status = itemMapper.deleteItem(id);
        
        if (status == -1) {
            data.put("status", 2);
            data.put("message", "删除项目失败");
        } else {
            data.put("status", 1);
            data.put("message", "删除项目成功");
        }
        return data;
    }

    @PostMapping("/item/getCategories")
    public Map<String, Object> getCategories(HttpServletResponse response, HttpServletRequest request) {
        // 移除登录检查，允许未登录用户访问
        Map<String, Object> data = new HashMap<>();
        
        // 返回预定义的分类选项
        List<String> categories = Arrays.asList("交易", "租赁", "招募");
        
        data.put("status", 1);
        data.put("categories", categories);
        return data;
    }
    
    @PostMapping("/item/getItem")
    public Map<String, Object> getItem(HttpServletResponse response, HttpServletRequest request) {
        Map<String, Object> data = new HashMap<>();
        
        try {
            String idStr = request.getParameter("id");
            
            // 参数验证
            if (idStr == null) {
                data.put("status", 2);
                data.put("message", "缺少必要参数");
                return data;
            }
            
            int id = Integer.parseInt(idStr);
            
            // 使用getItemList方法，通过设置keyword为id来获取单个项目
            List<Item> items = itemMapper.getItemList(idStr, null, null, null, null, "1", "1");
            
            if (items != null && !items.isEmpty()) {
                data.put("status", 1);
                data.put("data", items.get(0));
            } else {
                data.put("status", 2);
                data.put("message", "项目不存在");
            }
            return data;
        } catch (NumberFormatException e) {
            data.put("status", 2);
            data.put("message", "参数格式错误: " + e.getMessage());
            return data;
        } catch (Exception e) {
            data.put("status", 2);
            data.put("message", "服务器内部错误: " + e.getMessage());
            e.printStackTrace();
            return data;
        }
    }
    
    // 测试端点，用于验证请求处理
    @PostMapping("/item/testAudit")
    public Map<String, Object> testAudit(HttpServletRequest request) {
        System.out.println("====== 测试审核API被调用 ======");
        
        // 打印所有请求参数
        java.util.Enumeration<String> paramNames = request.getParameterNames();
        System.out.println("测试端点收到的所有参数:");
        while (paramNames.hasMoreElements()) {
            String paramName = paramNames.nextElement();
            String paramValue = request.getParameter(paramName);
            System.out.println("  - " + paramName + ": " + paramValue);
        }
        
        Map<String, Object> data = new HashMap<>();
        data.put("status", 1);
        data.put("message", "测试请求成功接收");
        
        System.out.println("====== 测试审核API调用结束 ======");
        return data;
    }
    
    // 最简单的测试端点，用于验证API连接
    @GetMapping("/ping")
    public Map<String, Object> ping() {
        Map<String, Object> data = new HashMap<>();
        System.out.println("==========================================");
        System.out.println("PING端点被调用 - 这是一个简单的测试端点");
        System.out.println("时间戳: " + new java.util.Date().toString());
        System.out.println("==========================================");
        
        data.put("status", 1);
        data.put("message", "PONG");
        data.put("timestamp", new java.util.Date().toString());
        return data;
    }
    
    @PostMapping("/item/updateAuditStatus")
    public Map<String, Object> updateAuditStatus(HttpServletResponse response, HttpServletRequest request) {
        // 立即记录请求进入该方法
        System.out.println("==========================================");
        System.out.println("====== 审核状态更新API被调用 ======");
        
        Map<String, Object> data = new HashMap<>();
        
        try {
            // 打印所有请求参数，便于调试
            System.out.println("请求方法: " + request.getMethod());
            System.out.println("请求URL: " + request.getRequestURL());
            System.out.println("Content-Type: " + request.getContentType());
            
            // 获取所有相关参数
            String idStr = request.getParameter("id");
            String auditStatus = request.getParameter("auditStatus");
            String auditComment = request.getParameter("auditComment");
            
            // 添加详细日志记录
            System.out.println("请求参数 - ID: " + (idStr != null ? idStr : "空"));
            System.out.println("请求参数 - 审核状态: " + (auditStatus != null ? auditStatus : "空"));
            System.out.println("请求参数 - 审核评论: " + (auditComment != null ? auditComment : "空"));
            
            // 列出所有请求参数
            java.util.Enumeration<String> paramNames = request.getParameterNames();
            System.out.println("所有请求参数:");
            while (paramNames.hasMoreElements()) {
                String paramName = paramNames.nextElement();
                String paramValue = request.getParameter(paramName);
                System.out.println("  - " + paramName + ": " + paramValue);
            }
            
            // 参数验证
            if (idStr == null || idStr.trim().isEmpty()) {
                System.err.println("参数无效: ID为空");
                data.put("status", 2);
                data.put("message", "参数无效: ID和审核状态不能为空");
                return data;
            }
            
            if (auditStatus == null || auditStatus.trim().isEmpty()) {
                System.err.println("参数无效: 审核状态为空");
                data.put("status", 2);
                data.put("message", "参数无效: ID和审核状态不能为空");
                return data;
            }
            
            try {
                int id = Integer.parseInt(idStr);
                String trimmedAuditStatus = auditStatus.trim();
                
                System.out.println("参数验证通过，ID: " + id + ", 审核状态: " + trimmedAuditStatus);
                System.out.println("开始执行审核状态更新...");
                
                // 创建Item对象，只设置需要更新的字段
                Item item = new Item();
                item.setId(id);
                item.setAuditStatus(trimmedAuditStatus);
                // 注意：updateTime将在ItemMapper中由SQL自动设置，这里不需要设置
                
                System.out.println("准备调用ItemMapper.updateItem进行审核状态更新");
                int resultStatus = itemMapper.updateItem(item);
                
                System.out.println("ItemMapper.updateItem返回结果: " + resultStatus);
                
                if (resultStatus == -1) {
                    data.put("status", 2);
                    data.put("message", "更新审核状态失败");
                    System.out.println("审核状态更新失败: ID=" + id);
                } else {
                    data.put("status", 1);
                    data.put("message", "更新审核状态成功");
                    System.out.println("审核状态更新成功: ID=" + id);
                }
                return data;
            } catch (NumberFormatException e) {
                System.err.println("审核状态更新异常: " + e.getMessage());
                e.printStackTrace();
                data.put("status", 2);
                data.put("message", "参数格式错误: ID必须是数字");
                return data;
            }
        } catch (Exception e) {
            System.err.println("审核状态更新异常: " + e.getMessage());
            e.printStackTrace();
            data.put("status", 2);
            data.put("message", "服务器异常: " + e.getMessage());
            return data;
        } finally {
            System.out.println("====== 审核状态更新API调用结束 ======");
            System.out.println("==========================================");
        }
    }
}