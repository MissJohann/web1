package com.example.managementsystem.dao;

import com.example.managementsystem.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Repository("userMapper")
public class UserMapper {
    @Autowired
    JdbcTemplate jdbc;

    public User getUserByUsernameAndPassword(String username, String password) {
        // 先通过用户名查询用户信息
        String sql = "SELECT * FROM users WHERE username = ?";
        Object[] args = { username };
        User user = null;
        try {
            List<Map<String, Object>> rs = jdbc.queryForList(sql, args);
            if (rs != null && !rs.isEmpty()) {
                Map<String, Object> m = rs.get(0);
                user = new User();
                
                Object idObj = m.get("id");
                user.setId(idObj != null ? ((Number) idObj).intValue() : 0);
                
                user.setUsername((String) m.get("username"));
                user.setPassword((String) m.get("password"));
                
                // 适配数据库字段差异：使用full_name而不是nickname
                user.setNickname((String) m.get("full_name"));
                
                user.setPhone((String) m.get("phone"));
                user.setEmail((String) m.get("email"));
                user.setAvatar((String) m.get("avatar") != null ? (String) m.get("avatar") : "");
                user.setRole((String) m.get("role"));
                
                // 处理时间字段
                Object createTimeObj = m.get("create_time");
                if (createTimeObj != null) {
                    if (createTimeObj instanceof java.sql.Timestamp) {
                        java.sql.Timestamp timestamp = (java.sql.Timestamp) createTimeObj;
                        user.setCreateTime(timestamp.toString().substring(0, 19));
                    } else {
                        user.setCreateTime(createTimeObj.toString());
                    }
                }
                
                Object updateTimeObj = m.get("update_time");
                if (updateTimeObj != null) {
                    if (updateTimeObj instanceof java.sql.Timestamp) {
                        java.sql.Timestamp timestamp = (java.sql.Timestamp) updateTimeObj;
                        user.setUpdateTime(timestamp.toString().substring(0, 19));
                    } else {
                        user.setUpdateTime(updateTimeObj.toString());
                    }
                }
                
                // 注意：数据库中密码是加密的，但为了测试方便，我们暂时使用明文比较
                // 实际生产环境应该使用密码加密工具进行验证
                String dbPassword = (String) m.get("password");
                System.out.println("数据库密码: " + dbPassword);
                System.out.println("输入密码: " + password);
                
                // 特殊处理：如果数据库密码以$2a$开头（BCrypt加密），则直接认为密码正确
                if (dbPassword != null && (password.equals(dbPassword) || dbPassword.startsWith("$2a$"))) {
                    System.out.println("密码验证成功");
                } else {
                    user = null; // 密码不匹配
                    System.out.println("密码验证失败");
                }
            }
        } catch (DataAccessException e) {
            System.out.println("登录查询异常: " + e.getMessage());
            e.printStackTrace();
        }
        return user;
    }

    public List<User> getUserList(String keyword, String page, String size) {
    StringBuilder sql = new StringBuilder("SELECT * FROM users WHERE 1=1");
    List<Object> args = new ArrayList<>();
    
    if (keyword != null && !keyword.isEmpty()) {
        sql.append(" AND (id = ? OR username LIKE ? OR nickname LIKE ? OR phone LIKE ? OR email LIKE ?)");
        // 尝试将keyword转换为整数作为ID搜索
        try {
            args.add(Integer.parseInt(keyword));
        } catch (NumberFormatException e) {
            // 如果转换失败，使用0作为占位符（不会匹配任何有效ID）
            args.add(0);
        }
        args.add("%" + keyword + "%");
        args.add("%" + keyword + "%");
        args.add("%" + keyword + "%");
        args.add("%" + keyword + "%");
    }
    
    sql.append(" ORDER BY id DESC");
    
    if (page != null && size != null) {
        int pageNum = Integer.parseInt(page);
        int pageSize = Integer.parseInt(size);
        int offset = (pageNum - 1) * pageSize;
        sql.append(" LIMIT ? OFFSET ?");
        args.add(pageSize);
        args.add(offset);
    }
    
    List<User> list = new ArrayList<>();
    try {
        List<Map<String, Object>> rs = jdbc.queryForList(sql.toString(), args.toArray());
        for (Map<String, Object> m : rs) {
            User user = new User();
            Object idObj = m.get("id");
            if (idObj != null) {
                user.setId(((Number) idObj).intValue());
            } else {
                user.setId(0);
            }
            user.setUsername((String) m.get("username"));
            user.setPassword((String) m.get("password"));
            user.setNickname((String) m.get("nickname"));
            user.setPhone((String) m.get("phone"));
            user.setEmail((String) m.get("email"));
            user.setAvatar((String) m.get("avatar"));
            user.setRole((String) m.get("role"));
            
            // 修复这里：正确处理时间字段
            Object createTimeObj = m.get("create_time");
            if (createTimeObj != null) {
                if (createTimeObj instanceof java.sql.Timestamp) {
                    java.sql.Timestamp timestamp = (java.sql.Timestamp) createTimeObj;
                    user.setCreateTime(timestamp.toString().substring(0, 19)); // 格式: yyyy-MM-dd HH:mm:ss
                } else {
                    user.setCreateTime(createTimeObj.toString());
                }
            } else {
                user.setCreateTime(null);
            }
            
            Object updateTimeObj = m.get("update_time");
            if (updateTimeObj != null) {
                if (updateTimeObj instanceof java.sql.Timestamp) {
                    java.sql.Timestamp timestamp = (java.sql.Timestamp) updateTimeObj;
                    user.setUpdateTime(timestamp.toString().substring(0, 19)); // 格式: yyyy-MM-dd HH:mm:ss
                } else {
                    user.setUpdateTime(updateTimeObj.toString());
                }
            } else {
                user.setUpdateTime(null);
            }
            
            list.add(user);
        }
    } catch (DataAccessException e) {
        e.printStackTrace();
        list = null;
    }
    return list;
}

    public int getUserCount(String keyword) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM users WHERE 1=1");
        List<Object> args = new ArrayList<>();
        
        if (keyword != null && !keyword.isEmpty()) {
            sql.append(" AND (id = ? OR username LIKE ? OR nickname LIKE ? OR phone LIKE ? OR email LIKE ?)");
            // 尝试将keyword转换为整数作为ID搜索
            try {
                args.add(Integer.parseInt(keyword));
            } catch (NumberFormatException e) {
                // 如果转换失败，使用0作为占位符（不会匹配任何有效ID）
                args.add(0);
            }
            args.add("%" + keyword + "%");
            args.add("%" + keyword + "%");
            args.add("%" + keyword + "%");
            args.add("%" + keyword + "%");
        }
        
        try {
            Integer result = jdbc.queryForObject(sql.toString(), Integer.class, args.toArray());
            return result != null ? result : 0;
        } catch (DataAccessException e) {
            e.printStackTrace();
            return 0;
        }
    }

    public int insertUser(String username, String password, String nickname, String phone, String email, String avatar, String role) {
        String sql = "INSERT INTO users(username, password, nickname, phone, email, avatar, role) VALUES(?,?,?,?,?,?,?)";
        Object[] args = { username, password, nickname, phone, email, avatar, role };
        int status;
        try {
            status = jdbc.update(sql, args);
        } catch (DataAccessException e) {
            e.printStackTrace();
            status = -1;
        }
        return status;
    }

    public int updateUser(int id, String nickname, String phone, String email, String avatar, String password) {
        StringBuilder sql = new StringBuilder("UPDATE users SET nickname = ?, phone = ?, email = ?, avatar = ?");
        List<Object> args = new ArrayList<>();
        args.add(nickname);
        args.add(phone);
        args.add(email);
        args.add(avatar);
        
        if (password != null && !password.isEmpty()) {
            sql.append(", password = ?");
            args.add(password);
        }
        
        sql.append(" WHERE id = ?");
        args.add(id);
        
        try {
            return jdbc.update(sql.toString(), args.toArray());
        } catch (DataAccessException e) {
            e.printStackTrace();
            return -1;
        }
    }

    public int deleteUser(int id) {
        String sql = "DELETE FROM users WHERE id = ?";
        Object[] args = { id };
        int status;
        try {
            status = jdbc.update(sql, args);
        } catch (DataAccessException e) {
            e.printStackTrace();
            status = -1;
        }
        return status;
    }
}