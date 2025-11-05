package com.example.managementsystem.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;

@Component
public class DatabaseInitializer implements ApplicationRunner {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        System.out.println("==================================================");
        System.out.println("开始数据库初始化检查...");
        
        // 检查并添加缺失的audit_status字段
        checkAndAddAuditStatusField();
        
        System.out.println("数据库初始化检查完成");
        System.out.println("==================================================");
    }

    private void checkAndAddAuditStatusField() {
        try {
            // 检查projects表是否存在audit_status字段
            String checkFieldSql = "SHOW COLUMNS FROM projects LIKE 'audit_status'";
            boolean fieldExists = jdbcTemplate.query(checkFieldSql, resultSet -> {
                return resultSet.next(); // 如果有结果，说明字段存在
            });

            if (!fieldExists) {
                System.out.println("projects表中缺少audit_status字段，正在添加...");
                
                // 添加audit_status字段
                String addFieldSql = "ALTER TABLE projects ADD COLUMN audit_status VARCHAR(20) DEFAULT '未审核' COMMENT '审核状态'";
                jdbcTemplate.execute(addFieldSql);
                
                System.out.println("audit_status字段添加成功！");
            } else {
                System.out.println("projects表中已存在audit_status字段，无需添加");
            }
        } catch (Exception e) {
            System.err.println("检查/添加audit_status字段时出错: " + e.getMessage());
            e.printStackTrace();
        }
    }
}