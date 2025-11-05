package com.example.managementsystem.dao;

import com.example.managementsystem.model.Item;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Repository("itemMapper")
public class ItemMapper {
    @Autowired
    JdbcTemplate jdbc;

    public List<Item> getItemList(String keyword, String category, String tags, String startTime, String endTime, String page, String size) {
        System.out.println("开始获取项目列表...");
        StringBuilder sql = new StringBuilder("SELECT * FROM projects WHERE 1=1");
        List<Object> args = new ArrayList<>();
        
        try {
            // 添加搜索条件
            if (keyword != null && !keyword.trim().isEmpty()) {
                sql.append(" AND (id = ? OR title LIKE ? OR description LIKE ?)");
                // 尝试将keyword转换为整数作为ID搜索
                try {
                    args.add(Integer.parseInt(keyword.trim()));
                } catch (NumberFormatException e) {
                    // 如果转换失败，使用0作为占位符（不会匹配任何有效ID）
                    args.add(0);
                }
                String searchPattern = "%" + keyword.trim() + "%";
                args.add(searchPattern);
                args.add(searchPattern);
            }
            
            if (category != null && !category.trim().isEmpty() && !category.equals("all")) {
                sql.append(" AND category = ?");
                args.add(category.trim());
            }
            
            if (tags != null && !tags.trim().isEmpty()) {
                sql.append(" AND tags LIKE ?");
                args.add("%" + tags.trim() + "%");
            }
            
            // 按ID降序排序
            sql.append(" ORDER BY id DESC");
            
            // 处理分页
            int pageNum = 1;
            int pageSize = 10;
            
            if (page != null && !page.isEmpty()) {
                try {
                    pageNum = Integer.parseInt(page);
                    if (pageNum < 1) pageNum = 1;
                } catch (NumberFormatException e) {
                    System.out.println("页码格式错误，使用默认值1");
                }
            }
            
            if (size != null && !size.isEmpty()) {
                try {
                    pageSize = Integer.parseInt(size);
                    if (pageSize < 1) pageSize = 10;
                    if (pageSize > 100) pageSize = 100; // 限制最大页面大小
                } catch (NumberFormatException e) {
                    System.out.println("每页数量格式错误，使用默认值10");
                }
            }
            
            int offset = (pageNum - 1) * pageSize;
            sql.append(" LIMIT ? OFFSET ?");
            args.add(pageSize);
            args.add(offset);
            
            System.out.println("执行SQL: " + sql.toString());
            System.out.println("参数: " + args);
            
            List<Item> list = new ArrayList<>();
            List<Map<String, Object>> rs = jdbc.queryForList(sql.toString(), args.toArray());
            System.out.println("查询返回记录数: " + rs.size());
            
            // 转换为Item对象
            for (Map<String, Object> m : rs) {
                try {
                    Item item = new Item();
                    
                    // 设置基本字段
                    item.setId(((Number) m.get("id")).intValue());
                    item.setTitle((String) m.get("title"));
                    item.setDescription((String) m.get("description"));
                    item.setCategory((String) m.get("category"));
                    item.setAmount(((Number) m.get("amount")).doubleValue());
                    item.setStatus((String) m.get("status"));
                    if (m.containsKey("audit_status")) {
                        item.setAuditStatus((String) m.get("audit_status"));
                    }
                    
                    // 设置发布者信息
                    if (m.containsKey("publisher_id") && m.get("publisher_id") != null) {
                        item.setPublisherId(((Number) m.get("publisher_id")).intValue());
                    }
                    if (m.containsKey("publisher_name")) {
                        item.setPublisherName((String) m.get("publisher_name"));
                    }
                    // 添加手机号和邮箱
                    if (m.containsKey("publisher_phone")) {
                        item.setPublisherPhone((String) m.get("publisher_phone"));
                    }
                    if (m.containsKey("publisher_email")) {
                        item.setPublisherEmail((String) m.get("publisher_email"));
                    }
                    // 添加地点
                    if (m.containsKey("location")) {
                        item.setLocation((String) m.get("location"));
                    }
                    // 添加发布时间
                    if (m.containsKey("publish_time") && m.get("publish_time") != null) {
                        item.setPublishTime(m.get("publish_time").toString());
                    }
                    
                    // 设置创建和更新时间信息
                    if (m.containsKey("created_at") && m.get("created_at") != null) {
                        item.setCreateTime(m.get("created_at").toString());
                    }
                    if (m.containsKey("updated_at") && m.get("updated_at") != null) {
                        item.setUpdateTime(m.get("updated_at").toString());
                    }
                    
                    list.add(item);
                    System.out.println("添加Item: " + item.getId() + " - " + item.getTitle());
                } catch (Exception e) {
                    System.out.println("处理记录时出错: " + e.getMessage());
                }
            }
            
            System.out.println("返回Item列表大小: " + list.size());
            return list;
        } catch (DataAccessException e) {
            System.out.println("数据库访问异常: " + e.getMessage());
            e.printStackTrace();
            return null;
        } catch (Exception e) {
            System.out.println("获取项目列表时发生未知异常: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    public int getItemCount(String keyword, String category, String tags, String startTime, String endTime) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM projects WHERE 1=1");
        List<Object> args = new ArrayList<>();
        
        if (keyword != null && !keyword.isEmpty()) {
            sql.append(" AND (id = ? OR title LIKE ? OR description LIKE ? OR publisher_name LIKE ?)");
            // 尝试将keyword转换为整数作为ID搜索
            try {
                args.add(Integer.parseInt(keyword.trim()));
            } catch (NumberFormatException e) {
                // 如果转换失败，使用0作为占位符（不会匹配任何有效ID）
                args.add(0);
            }
            args.add("%" + keyword + "%");
            args.add("%" + keyword + "%");
            args.add("%" + keyword + "%");
        }
        
        if (category != null && !category.isEmpty() && !category.equals("all")) {
            sql.append(" AND category = ?");
            args.add(category);
        }
        
        if (tags != null && !tags.isEmpty()) {
            sql.append(" AND tags LIKE ?");
            args.add("%" + tags + "%");
        }
        
        if (startTime != null && !startTime.isEmpty()) {
            sql.append(" AND publish_time >= ?");
            args.add(startTime);
        }
        
        if (endTime != null && !endTime.isEmpty()) {
            sql.append(" AND publish_time <= ?");
            args.add(endTime);
        }
        
        try {
            Integer result = jdbc.queryForObject(sql.toString(), Integer.class, args.toArray());
            return result != null ? result : 0;
        } catch (DataAccessException e) {
            e.printStackTrace();
            return 0;
        }
    }

    public int insertItem(Item item) {
        // 根据实际数据库projects表结构修改SQL语句，添加audit_status字段
        String sql = "INSERT INTO projects (title, description, publisher_id, publisher_name, publisher_phone, publisher_email, category, tags, location, amount, status, audit_status, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        System.out.println("执行插入SQL: " + sql);
        
        // 打印参数值
        System.out.println("参数值: title=" + item.getTitle() + ", description=" + item.getDescription() + ", category=" + item.getCategory());
        
        // 确保category值符合数据库ENUM类型要求
        String validCategory = item.getCategory();
        if (validCategory == null || !(validCategory.equals("交易") || validCategory.equals("租赁") || validCategory.equals("招募"))) {
            validCategory = "交易"; // 默认使用第一个选项
            System.out.println("修正category值为默认值: " + validCategory);
        }
        
        Object[] args = {
                item.getTitle(),
                item.getDescription(),
                item.getPublisherId(),
                item.getPublisherName() != null ? item.getPublisherName() : "",
                item.getPublisherPhone() != null ? item.getPublisherPhone() : "",
                item.getPublisherEmail() != null ? item.getPublisherEmail() : "",
                validCategory, // 使用验证后的类别
                item.getTags() != null ? item.getTags() : "",
                item.getLocation() != null ? item.getLocation() : "",
                item.getAmount() != 0 ? item.getAmount() : 0.0,
                "active", // 默认状态
                "未审核", // 默认审核状态
                new java.sql.Timestamp(System.currentTimeMillis()),
                new java.sql.Timestamp(System.currentTimeMillis())
        };
        
        try {
            int result = jdbc.update(sql, args);
            System.out.println("插入结果: " + result);
            return result;
        } catch (Exception e) {
            System.out.println("插入异常: " + e.getMessage());
            e.printStackTrace();
            return 0;
        }
    }

    public int updateItem(Item item) {
        try {
            // 添加参数校验
            if (item.getId() <= 0) {
                System.out.println("更新参数无效: id=" + item.getId());
                return -1;
            }
            
            System.out.println("开始执行项目更新操作，ID: " + item.getId());
            
            // 验证项目是否存在
            String checkSql = "SELECT COUNT(*) FROM projects WHERE id=?";
            Integer count = jdbc.queryForObject(checkSql, Integer.class, item.getId());
            if (count == null || count == 0) {
                System.out.println("错误: ID为 " + item.getId() + " 的项目记录不存在");
                return -1;
            }
            
            // 根据是否提供title字段来判断是完整更新还是仅更新审核状态
            boolean isAuditUpdate = item.getTitle() == null;
            System.out.println("更新类型: " + (isAuditUpdate ? "仅审核状态更新" : "完整更新"));
            
            if (isAuditUpdate) {
                // 确保auditStatus不为空
                String auditStatusValue = item.getAuditStatus();
                if (auditStatusValue == null || auditStatusValue.trim().isEmpty()) {
                    auditStatusValue = "未审核";
                    System.out.println("审核状态为空，设置为默认值: 未审核");
                }
                
                System.out.println("审核状态值: " + auditStatusValue);
                
                // 仅更新审核状态的SQL
                String auditSql = "UPDATE projects SET audit_status=?, updated_at=? WHERE id=?";
                System.out.println("执行审核状态更新SQL: " + auditSql);
                
                Object[] auditParams = {
                    auditStatusValue,
                    new java.sql.Timestamp(System.currentTimeMillis()),
                    item.getId()
                };
                System.out.println("审核更新参数数组: " + Arrays.toString(auditParams));
                
                try {
                    int rowsAffected = jdbc.update(auditSql, auditParams);
                    System.out.println("审核状态更新影响行数: " + rowsAffected);
                    
                    // 验证更新结果
                    String verifySql = "SELECT audit_status FROM projects WHERE id=?";
                    String updatedStatus = jdbc.queryForObject(verifySql, String.class, item.getId());
                    System.out.println("更新后审核状态: " + updatedStatus);
                    
                    return rowsAffected > 0 ? 1 : -1;
                } catch (Exception e) {
                    System.out.println("执行审核状态更新SQL时出错: " + e.getMessage());
                    e.printStackTrace();
                    return -1;
                }
            } else {
                // 完整更新的SQL，添加audit_status字段
                String sql = "UPDATE projects SET title=?, description=?, publisher_name=?, publisher_phone=?, publisher_email=?, category=?, tags=?, publish_time=?, location=?, amount=?, status=?, audit_status=?, updated_at=? WHERE id=?";
                
                if (item.getTitle().trim().isEmpty()) {
                    System.out.println("更新参数无效: title为空");
                    return -1;
                }
                
                // 确保category值符合数据库ENUM类型要求
                String validCategory = item.getCategory();
                if (validCategory == null || !(validCategory.equals("交易") || validCategory.equals("租赁") || validCategory.equals("招募"))) {
                    validCategory = "交易"; // 默认使用第一个选项
                    System.out.println("修正category值为默认值: " + validCategory);
                }
                
                System.out.println("执行完整更新SQL: " + sql);
                System.out.println("更新ID: " + item.getId() + ", 标题: " + item.getTitle() + ", 类别: " + validCategory);
                
                int rowsAffected = jdbc.update(sql, 
                    item.getTitle().trim(), 
                    item.getDescription() != null ? item.getDescription().trim() : "", 
                    item.getPublisherName() != null ? item.getPublisherName().trim() : "", 
                    item.getPublisherPhone() != null ? item.getPublisherPhone().trim() : "", 
                    item.getPublisherEmail() != null ? item.getPublisherEmail().trim() : "", 
                    validCategory, // 使用验证后的类别
                    item.getTags() != null ? item.getTags().trim() : "", 
                    item.getPublishTime(), 
                    item.getLocation() != null ? item.getLocation().trim() : "", 
                    item.getAmount() != 0 ? item.getAmount() : 0.0, 
                    item.getStatus() != null ? item.getStatus() : "active", 
                    item.getAuditStatus() != null ? item.getAuditStatus() : "未审核",
                    new java.sql.Timestamp(System.currentTimeMillis()), 
                    item.getId()
                );
                
                System.out.println("完整更新影响行数: " + rowsAffected);
                return rowsAffected > 0 ? 1 : -1; // 成功返回1，失败返回-1
            }
        } catch (Exception e) {
            System.out.println("更新异常: " + e.getMessage());
            e.printStackTrace();
            return -1;
        }
    }

    public int deleteItem(int id) {
        String sql = "DELETE FROM projects WHERE id = ?";
        Object[] args = { id };
        try {
            // 参数校验
            if (id <= 0) {
                System.out.println("删除参数无效: id=" + id);
                return -1;
            }
            
            System.out.println("执行删除SQL: " + sql);
            System.out.println("删除ID: " + id);
            
            int rowsAffected = jdbc.update(sql, args);
            System.out.println("删除影响行数: " + rowsAffected);
            return rowsAffected > 0 ? 1 : -1; // 成功返回1，失败返回-1
        } catch (Exception e) {
            System.out.println("删除异常: " + e.getMessage());
            e.printStackTrace();
            return -1;
        }
    }
}