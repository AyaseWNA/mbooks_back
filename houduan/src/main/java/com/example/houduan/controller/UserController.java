package com.example.houduan.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;  // 【Spring Boot】依赖注入注解
import org.springframework.http.HttpStatus;  // 【Spring Boot】HTTP状态码
import org.springframework.http.ResponseEntity;  // 【Spring Boot】HTTP响应实体
import org.springframework.web.bind.annotation.CrossOrigin;  // 【Spring Boot】跨域注解
import org.springframework.web.bind.annotation.DeleteMapping;  // 【Spring Boot】DELETE请求注解
import org.springframework.web.bind.annotation.GetMapping;  // 【Spring Boot】GET请求注解
import org.springframework.web.bind.annotation.PathVariable;  // 【Spring Boot】路径变量注解
import org.springframework.web.bind.annotation.PutMapping;  // 【Spring Boot】PUT请求注解
import org.springframework.web.bind.annotation.RequestBody;  // 【Spring Boot】请求体注解
import org.springframework.web.bind.annotation.RequestMapping;  // 【Spring Boot】请求映射注解
import org.springframework.web.bind.annotation.RequestParam;  // 【Spring Boot】请求参数注解
import org.springframework.web.bind.annotation.RestController;  // 【Spring Boot】REST控制器注解

import org.springframework.data.domain.Page;  // 【Spring Data】分页结果
import org.springframework.data.domain.Pageable;  // 【Spring Data】分页参数
import org.springframework.data.domain.PageRequest;  // 【Spring Data】分页请求

import com.example.houduan.entity.User;  // 用户实体类
import com.example.houduan.entity.UserStatus;  // 用户状态枚举
import com.example.houduan.service.UserService;  // 用户服务

/**
 * UserController类 - 用户管理控制器（REST API）
 *
 * 【设计模式】：MVC架构中的Controller层
 * 作用：
 * 1. 接收HTTP请求（GET、PUT、DELETE）
 *  * 2. 调用Service层处理业务逻辑
 * 3. 返回JSON格式的响应给前端
 *
 * 【RESTful API设计】：
 * GET    /api/users/profile          - 获取当前登录用户的个人信息
 * PUT    /api/users/profile          - 更新当前登录用户的个人信息
 * PUT    /api/users/change-password  - 修改当前登录用户的密码
 * GET    /api/users                  - 管理员：分页获取用户列表（支持关键词搜索）
 * PUT    /api/users/{id}/status      - 管理员：更新用户状态（ACTIVE/DISABLED）
 * DELETE /api/users/{id}             - 管理员：删除用户
 */
@RestController  // 【Spring Boot注解】标记这是REST控制器，自动将返回值转为JSON
@RequestMapping("/api/users")  // 【Spring Boot注解】设置基础路径
@CrossOrigin(origins = "*")  // 【Spring Boot注解】允许跨域请求，支持前端调用
public class UserController {

    // 【Spring Boot依赖注入】自动注入UserService
    @Autowired
    private UserService userService;

    /**
     * 获取当前用户的个人信息
     * 【HTTP方法】：GET /api/users/profile
     * 【前端调用】：axios.get('http://localhost:8080/api/users/profile')
     */
    @GetMapping("/profile")
    public ResponseEntity<Map<String, Object>> getProfile() {
        try {
            // TODO: 从认证上下文中获取当前登录用户ID（完成JWT后替换）
            Long currentUserId = 1L; // 占位示例
            User user = userService.findById(currentUserId);
            if (user != null) {
                // TODO: 建议映射为 UserResponse DTO，避免返回敏感字段
                return createSuccessResponse("获取个人信息成功", user);
            } else {
                return createErrorResponse("用户不存在，ID：" + currentUserId);
            }
        } catch (Exception e) {
            return createErrorResponse("获取个人信息失败：" + e.getMessage());
        }
    }

    /**
     * 更新当前用户的个人信息
     * 【HTTP方法】：PUT /api/users/profile
     * 【前端调用】：axios.put('http://localhost:8080/api/users/profile', {realName: '张三', avatarUrl: 'http://...' })
     */
    @PutMapping("/profile")
    public ResponseEntity<Map<String, Object>> updateProfile(@RequestBody Map<String, Object> body) {
        try {
            // TODO: 从认证上下文中获取当前登录用户ID（完成JWT后替换）
            Long currentUserId = 1L; // 占位示例

            String realName = body.get("realName") == null ? null : body.get("realName").toString();
            String avatarUrl = body.get("avatarUrl") == null ? null : body.get("avatarUrl").toString();

            User updated = userService.updateProfile(currentUserId, realName, avatarUrl);
            // TODO: 建议映射为 UserResponse DTO
            return createSuccessResponse("个人信息更新成功", updated);
        } catch (IllegalArgumentException e) {
            return createErrorResponse("更新失败：" + e.getMessage());
        } catch (Exception e) {
            return createErrorResponse("更新个人信息失败：" + e.getMessage());
        }
    }

    /**
     * 修改密码
     * 【HTTP方法】：PUT /api/users/change-password
     * 【前端调用】：axios.put('http://localhost:8080/api/users/change-password', {currentPassword:'old', newPassword:'new', confirmPassword:'new'})
     */
    @PutMapping("/change-password")
    public ResponseEntity<Map<String, Object>> changePassword(@RequestBody Map<String, Object> body) {
        try {
            // TODO: 从认证上下文中获取当前登录用户ID（完成JWT后替换）
            Long currentUserId = 1L; // 占位示例

            String currentPassword = body.get("currentPassword") == null ? null : body.get("currentPassword").toString();
            String newPassword = body.get("newPassword") == null ? null : body.get("newPassword").toString();
            String confirmPassword = body.get("confirmPassword") == null ? null : body.get("confirmPassword").toString();

            if (newPassword == null || !newPassword.equals(confirmPassword)) {
                return createErrorResponse("新密码与确认密码不一致");
            }

            userService.changePassword(currentUserId, currentPassword, newPassword);
            return createSuccessResponse("密码修改成功", null);
        } catch (IllegalArgumentException e) {
            return createErrorResponse("修改失败：" + e.getMessage());
        } catch (Exception e) {
            return createErrorResponse("修改密码失败：" + e.getMessage());
        }
    }

    /**
     * 管理员：分页获取用户列表
     * 【HTTP方法】：GET /api/users?page=0&size=10&keyword=test
     * 【前端调用】：axios.get('http://localhost:8080/api/users', { params: { page:0, size:10, keyword:'abc' }})
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> listUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {
        try {
            // TODO: 鉴权控制 @PreAuthorize("hasRole('ADMIN')") 在安全配置完成后启用
            Pageable pageable = PageRequest.of(page, size);
            Page<User> result = userService.findUsers(keyword, pageable);

            Map<String, Object> data = new HashMap<>();
            data.put("content", result.getContent());
            data.put("totalElements", result.getTotalElements());
            data.put("totalPages", result.getTotalPages());
            data.put("pageNumber", result.getNumber());
            data.put("pageSize", result.getSize());

            return createSuccessResponse("获取用户列表成功", data);
        } catch (Exception e) {
            return createErrorResponse("获取用户列表失败：" + e.getMessage());
        }
    }

    /**
     * 管理员：更新用户状态（ACTIVE/DISABLED）
     * 【HTTP方法】：PUT /api/users/{id}/status?status=ACTIVE
     * 【前端调用】：axios.put('http://localhost:8080/api/users/1/status?status=DISABLED')
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<Map<String, Object>> updateUserStatus(@PathVariable Long id,
                                                                @RequestParam String status) {
        try {
            // TODO: 鉴权控制 @PreAuthorize("hasRole('ADMIN')") 在安全配置完成后启用
            UserStatus target;
            try {
                target = UserStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException e) {
                return createErrorResponse("无效的用户状态：" + status + "（可用：ACTIVE, DISABLED）");
            }

            userService.updateUserStatus(id, target);
            return createSuccessResponse("用户状态更新成功", null);
        } catch (IllegalArgumentException e) {
            return createErrorResponse("更新失败：" + e.getMessage());
        } catch (Exception e) {
            return createErrorResponse("更新用户状态失败：" + e.getMessage());
        }
    }

    /**
     * 管理员：删除用户
     * 【HTTP方法】：DELETE /api/users/{id}
     * 【前端调用】：axios.delete('http://localhost:8080/api/users/1')
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteUser(@PathVariable Long id) {
        try {
            // TODO: 鉴权控制 @PreAuthorize("hasRole('ADMIN')") 在安全配置完成后启用
            userService.deleteUser(id);
            return createSuccessResponse("用户删除成功", null);
        } catch (Exception e) {
            return createErrorResponse("删除用户失败：" + e.getMessage());
        }
    }

    // ========== 辅助方法 ==========
    /**
     * 创建成功响应
     * 【统一响应格式】：{success: true, message: "消息", data: 数据}
     */
    private ResponseEntity<Map<String, Object>> createSuccessResponse(String message, Object data) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", message);
        response.put("data", data);
        return ResponseEntity.ok(response);
    }

    /**
     * 创建错误响应
     * 【统一响应格式】：{success: false, message: "错误消息", data: null}
     */
    private ResponseEntity<Map<String, Object>> createErrorResponse(String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", message);
        response.put("data", null);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }
}
