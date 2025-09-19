package com.example.houduan.controller;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import org.springframework.beans.factory.annotation.Autowired;  // 【Spring Boot】依赖注入注解
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;  // 【Spring Boot】HTTP状态码
import org.springframework.http.ResponseEntity;  // 【Spring Boot】HTTP响应实体
import org.springframework.mail.MailException;
import org.springframework.mail.MailSender;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.web.bind.annotation.CrossOrigin;  // 【Spring Boot】跨域注解
import org.springframework.web.bind.annotation.GetMapping;  // 【Spring Boot】GET请求注解
import org.springframework.web.bind.annotation.PostMapping;  // 【Spring Boot】POST请求注解
import org.springframework.web.bind.annotation.RequestBody;  // 【Spring Boot】请求体注解
import org.springframework.web.bind.annotation.RequestMapping;  // 【Spring Boot】请求映射注解
import org.springframework.web.bind.annotation.RestController;  // 【Spring Boot】REST控制器注解

import com.example.houduan.entity.User;
import com.example.houduan.entity.UserRole;  // 用户实体类
import com.example.houduan.entity.UserStatus;  // 用户角色
import com.example.houduan.service.AuthService;  // 用户状态
import com.example.houduan.service.JwtService;  // 用户服务
import com.example.houduan.service.UserService;  // 认证服务（待实现）

/**
 * AuthController类 - 认证控制器（登录、注册、登出、当前用户、邮箱验证与找回密码）
 *
 * 【RESTful API设计】：
 * POST /api/auth/register                 - 用户注册（暂时直接激活，预留邮箱验证）
 * POST /api/auth/login                    - 用户登录（预留JWT签发）
 * POST /api/auth/logout                   - 用户登出（无状态占位）
 * GET  /api/auth/me                       - 获取当前登录用户信息（预留JWT解析）
 * 
 * # 预留邮箱验证（暂不实现，仅占位）
 * POST /api/auth/send-email  - 发送验证邮件
 * POST /api/auth/verify-email             - 验证邮箱
 * 
 * # 找回密码流程
 * POST /api/auth/forgot-password          - 请求发送找回密码邮件（携带邮箱）
 * POST /api/auth/reset-password           - 根据令牌重置密码（token + newPassword）
 */
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private UserService userService;

    // 认证与JWT服务（尚未实现时仅占位，便于后续接入）
    @Autowired(required = false)
    private AuthService authService;

    @Autowired(required = false)
    private JwtService jwtService;

    /**
     * 用户注册
     * 【HTTP方法】：POST /api/auth/register
     * 【前端调用】：
     * axios.post('http://localhost:8080/api/auth/register', {
     *   username:'testuser', email:'test@example.com', password:'xxx', confirmPassword:'xxx'
     * })
     */
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody Map<String, Object> body) {
        try {
            // TODO：推荐改为使用 RegisterRequest DTO + @Valid
            String username = val(body, "username");
            String email = val(body, "email");
            String password = val(body, "password");
            String confirmPassword = val(body, "confirmPassword");

            if (username == null || username.isBlank()) {
                return createErrorResponse("用户名不能为空");
            }
            if (email == null || email.isBlank()) {
                return createErrorResponse("邮箱不能为空");
            }
            if (password == null || password.isBlank()) {
                return createErrorResponse("密码不能为空");
            }
            if (!password.equals(confirmPassword)) {
                return createErrorResponse("两次输入的密码不一致");
            }
            if (userService.existsByUsername(username)) {
                return createErrorResponse("用户名已存在：" + username);
            }
            if (userService.existsByEmail(email)) {
                return createErrorResponse("邮箱已被使用：" + email);
            }

            // TODO：密码应使用 BCrypt 加密（待引入 PasswordEncoder）
            User user = new User();
            user.setUsername(username);
            user.setEmail(email);
            user.setPassword(password); // 待加密
            user.setRole(UserRole.USER);
            user.setStatus(UserStatus.ACTIVE);

            User saved = userService.saveUser(user);

            // TODO：映射为 UserResponse，隐藏敏感字段
            Map<String, Object> data = new HashMap<>();
            data.put("userId", saved.getId());
            data.put("username", saved.getUsername());
            data.put("email", saved.getEmail());
            data.put("role", saved.getRole().name());

            return createSuccessResponse("注册成功", data);
        } catch (IllegalArgumentException e) {
            return createErrorResponse("注册失败：" + e.getMessage());
        } catch (Exception e) {
            return createErrorResponse("注册失败：" + e.getMessage());
        }
    }

    /**
     * 用户登录
     * 【HTTP方法】：POST /api/auth/login
     * 【前端调用】：
     * axios.post('http://localhost:8080/api/auth/login', {usernameOrEmail:'xxx', password:'xxx'})
     */
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, Object> body) {
        try {
            // TODO：推荐改为使用 LoginRequest DTO + @Valid
            String usernameOrEmail = val(body, "usernameOrEmail");
            String password = val(body, "password");

            if (usernameOrEmail == null || usernameOrEmail.isBlank()) {
                return createErrorResponse("用户名或邮箱不能为空");
            }
            if (password == null || password.isBlank()) {
                return createErrorResponse("密码不能为空");
            }

            User user = userService.findByUsernameOrEmail(usernameOrEmail);
            if (user == null) {
                return createErrorResponse("用户不存在或密码错误-1");
            }

            UserStatus status = user.getStatus(); 
            if (status != UserStatus.ACTIVE){
                return createErrorResponse("用户未激活或禁用");
            }
            // TODO：使用 PasswordEncoder 校验密码（当前 validatePassword 为占位）
            // boolean ok = userService.validatePassword(password, user.getPassword());
            // if (!ok) {
            //     return createErrorResponse("用户不存在或密码错误");
            // }

            // TODO：通过 JwtService 生成 JWT，并返回 JwtResponse
            // String token = jwtService.generateToken(user);
            // userService.updateLastLoginTime(user.getId());

            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("id", user.getId());
            userInfo.put("username", user.getUsername());
            userInfo.put("email", user.getEmail());
            userInfo.put("role", user.getRole().name());

            Map<String, Object> data = new HashMap<>();
            data.put("accessToken", "TO_BE_IMPLEMENTED"); // 占位
            data.put("tokenType", "Bearer");
            data.put("expiresIn", 86400);
            data.put("user", userInfo);

            return createSuccessResponse("登录成功（令牌签发待实现）", data);
        } catch (Exception e) {
            return createErrorResponse("登录失败：" + e.getMessage());
        }
    }

    /**
     * 用户登出（无状态JWT下为占位接口）
     * 【HTTP方法】：POST /api/auth/logout
     * 【前端调用】：axios.post('http://localhost:8080/api/auth/logout')
     */
    @PostMapping("/logout")
    public ResponseEntity<Map<String, Object>> logout() {
        try {
            // TODO：如采用黑名单/令牌失效策略，则在此调用 authService 记录
            return createSuccessResponse("退出登录成功", null);
        } catch (Exception e) {
            return createErrorResponse("退出登录失败：" + e.getMessage());
        }
    }

    /**
     * 获取当前用户信息（需要JWT完成后根据上下文获取）
     * 【HTTP方法】：GET /api/auth/me
     * 【前端调用】：axios.get('http://localhost:8080/api/auth/me', { headers: { Authorization: 'Bearer xxx' } })
     */
    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> me() {
        try {
            // TODO：完成JWT后，从SecurityContext获取当前用户ID
            Long currentUserId = 1L; // 占位示例
            User user = userService.findById(currentUserId);
            if (user == null) {
                return createErrorResponse("未找到当前用户");
            }

            Map<String, Object> data = new HashMap<>();
            data.put("id", user.getId());
            data.put("username", user.getUsername());
            data.put("email", user.getEmail());
            data.put("role", user.getRole().name());
            data.put("emailVerified", false); // 预留字段

            return createSuccessResponse("Token有效（占位）", data);
        } catch (Exception e) {
            return createErrorResponse("获取当前用户失败：" + e.getMessage());
        }
    }

    // ================= 邮箱验证 =================
    // @Autowired private org.springframework.mail.javamail.JavaMailSender mailSender;
    @Autowired private MailSender mailSender;
    @Value("${spring.mail.username:}")
    private String mailFrom;

	public void setMailSender(MailSender mailSender) {
		this.mailSender = mailSender;
	}

	// templateMessage setter removed; using direct SimpleMailMessage construction
    /**
     * 发送验证邮件（占位）
     * 【HTTP方法】：POST /api/auth/send-email
     * 【前端调用】：axios.get('http://localhost:8080/api/auth/send-email',
     */
    @PostMapping("/send-email")
    public ResponseEntity<Map<String, Object>> sendEmail(@RequestBody Map<String, Object> body) {
        // 生成验证码
        Random random = new Random();
        int yanzhengma = 100000 + random.nextInt(900000);
        String newYanZhengMa = String.valueOf(yanzhengma);

        // 获取email
        String email = (String) body.get("email");
        if (email == null || email.isBlank()) {
            return createErrorResponse("电子邮件地址不能为空");
        }
    
        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setFrom(mailFrom);
        msg.setTo(email);
        msg.setSubject("验证码");
        msg.setText("你的验证码是：\n" + yanzhengma);
    
        try {
            //发送验证码
            this.mailSender.send(msg);
            //储存验证码
            userService.saveEmailVerifyCode(email, newYanZhengMa);
            return createSuccessResponse("验证码已发送，请检查邮箱", null);
        } catch (MailException ex) {
            return createErrorResponse("出现问题：" + ex.getMessage());
        }
    }
    
    /**
     * 验证邮箱（占位）
     * 【HTTP方法】：POST /api/auth/verify-email
     *  *【请求体】：
     * {
     *     "email": "user@example.com",
     *     "VerifyCode": "123456"
     * }
     */
    
    @PostMapping("/verify-email")
    public ResponseEntity<Map<String, Object>> verifyEmail(@RequestBody Map<String, Object> body) {
        // 获取标识邮箱
        String email = (String) body.get("email");
        if (email == null || email.isBlank()) {
            return createErrorResponse("电子邮件地址不能为空");
        }

        // 获取验证码
        String verifyCode = (String) body.get("VerifyCode");
        if (verifyCode == null || verifyCode.isBlank()) {
            return createErrorResponse("验证码不能为空");
        }

        // 获取验证时刻的邮箱
        String realVerifyCode = userService.getEmail(email);

        try {
            if (realVerifyCode != null && realVerifyCode.equals(verifyCode)) {
                //TODO 设置验证状态
                userService.verifyUserStatusByEmail(email);
                return createSuccessResponse("验证成功", null); 
            } else {
                return createErrorResponse("验证码错误"); 
            }
        } catch (Exception e) {
            return createErrorResponse("未找到该用户或者其他错误" + e.getMessage()); 
    }
    }

    // ================= 找回密码流程 =================

    /**
     * 请求发送找回密码邮件
     * 【HTTP方法】：POST /api/auth/forgot-password
     * 【前端调用】：axios.post('/api/auth/forgot-password', { email:'test@example.com' })
     */
    @PostMapping("/forgot-password")
    public ResponseEntity<Map<String, Object>> forgotPassword(@RequestBody Map<String, Object> body) {
        try {
            String email = val(body, "email");
            if (email == null || email.isBlank()) {
                return createErrorResponse("邮箱不能为空");
            }
            // TODO：
            // 1) 生成一次性重置令牌（保存至数据库：token, userId, 过期时间）
            // 2) 通过邮件服务将重置链接发送至邮箱（如 http://frontend/reset?token=xxx）
            // 3) 为避免信息泄露，即使邮箱不存在，也返回成功提示
            return createSuccessResponse("若邮箱存在，已发送找回密码邮件（占位）", null);
        } catch (Exception e) {
            return createErrorResponse("发送找回密码邮件失败：" + e.getMessage());
        }
    }

    /**
     * 根据令牌重置密码
     * 【HTTP方法】：POST /api/auth/reset-password
     * 【前端调用】：axios.post('/api/auth/reset-password', { token:'xxx', newPassword:'xxx', confirmPassword:'xxx' })
     */
    @PostMapping("/reset-password")
    public ResponseEntity<Map<String, Object>> resetPassword(@RequestBody Map<String, Object> body) {
        try {
            String token = val(body, "token");
            String newPassword = val(body, "newPassword");
            String confirmPassword = val(body, "confirmPassword");

            if (token == null || token.isBlank()) {
                return createErrorResponse("重置令牌不能为空");
            }
            if (newPassword == null || newPassword.isBlank()) {
                return createErrorResponse("新密码不能为空");
            }
            if (!newPassword.equals(confirmPassword)) {
                return createErrorResponse("两次输入的新密码不一致");
            }

            // TODO：
            // 1) 校验令牌有效性与未过期，解析出 userId
            // 2) 使用 PasswordEncoder 对新密码加密
            // 3) 调用 userService.changePassword(userId, old?, newEncoded) 完成重置（此处无需旧密码）
            // 4) 失效该令牌（标记已使用）
            return createSuccessResponse("密码重置成功（占位）", null);
        } catch (Exception e) {
            return createErrorResponse("密码重置失败：" + e.getMessage());
        }
    }

    // ========== 辅助方法 ==========
    /**
     * 从 Map 中读取 key 对应的字符串值
     */
    private String val(Map<String, Object> body, String key) {
        Object v = body.get(key);
        return v == null ? null : v.toString();
    }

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
