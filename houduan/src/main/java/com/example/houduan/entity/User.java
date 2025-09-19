package com.example.houduan.entity;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * User实体类 - 对应数据库中的users表
 */
@Entity  // 告诉Spring这是一个数据库实体类
@Table(name = "users")  // 指定对应的数据库表名
public class User {
    
    /**
     * 用户ID-主键字段
     */
    @Id  // 标记这是主键
    @GeneratedValue(strategy = GenerationType.IDENTITY)  // 自动递增
    private Long id;
    
    /**
     * 用户名 - 必须唯一
     */
    @Column(name = "username", unique = true, nullable = false, length = 50)
    private String username;  // 修正：char -> String
    
    /**
     * 邮箱地址 - 必须唯一
     */
    @Column(name = "email", unique = true, nullable = false, length = 100)
    private String email;  // 修正：char -> String
    
    /**
     * BCrypt加密密码 - 不在JSON中显示
     */
    @JsonIgnore
    @Column(name = "password", nullable = false)  // 修正：密码不应该unique
    private String password;

    /**
     * 用户角色 - 枚举类型
     */
    @Enumerated(EnumType.STRING)  // 修正：需要枚举注解
    @Column(name = "role", nullable = false)
    private UserRole role = UserRole.USER;  // 修正：使用枚举类型

    /**
     * 账户状态 - 枚举类型
     */
    @Enumerated(EnumType.STRING)  // 修正：需要枚举注解
    @Column(name = "status", nullable = false)
    private UserStatus status = UserStatus.PENDING;  // 修正：使用枚举类型

    /**
     * 真实姓名 - 可选字段
     */
    @Column(name = "real_name", length = 50)  // 修正：字段名使用驼峰命名
    private String realName;

    /**
     * 头像URL - 可选字段
     */
    @Column(name = "avatar_url")  // 修正：字段名使用驼峰命名
    private String avatarUrl;
        
    /**
     * 创建时间 - 自动设置
     */
    @CreationTimestamp  // 修正：使用时间戳注解
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;  // 修正：使用LocalDateTime

    /**
     * 更新时间 - 自动更新
     */
    @UpdateTimestamp  // 修正：使用时间戳注解
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;  // 修正：使用LocalDateTime

    /**
     * 最后登录时间 - 可选字段
     */
    @Column(name = "last_login_at")
    private LocalDateTime lastLoginAt;  // 修正：使用LocalDateTime

    // ========== 构造函数 ==========
    
    /**
     * 无参构造函数 - JPA要求必须有
     */
    public User() {  // 修正：构造函数名必须与类名一致，且无返回类型
    }
    
    /**
     * 有参构造函数 - 方便创建用户对象
     */
    public User(String username, String email, String password) {  // 修正：构造函数名和参数
        this.username = username;
        this.email = email;
        this.password = password;
    }
    
    // ========== Getter和Setter方法 ==========
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    public UserRole getRole() {
        return role;
    }
    
    public void setRole(UserRole role) {
        this.role = role;
    }
    
    public UserStatus getStatus() {
        return status;
    }
    
    public void setStatus(UserStatus status) {
        this.status = status;
    }
    
    public String getRealName() {
        return realName;
    }
    
    public void setRealName(String realName) {
        this.realName = realName;
    }
    
    public String getAvatarUrl() {
        return avatarUrl;
    }
    
    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    public LocalDateTime getLastLoginAt() {
        return lastLoginAt;
    }
    
    public void setLastLoginAt(LocalDateTime lastLoginAt) {
        this.lastLoginAt = lastLoginAt;
    }
    
    // ========== toString方法 ==========
    
    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", role=" + role +
                ", status=" + status +
                ", realName='" + realName + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}
