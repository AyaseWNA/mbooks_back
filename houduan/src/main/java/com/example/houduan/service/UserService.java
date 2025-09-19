package com.example.houduan.service;

import java.util.Optional;
import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Autowired;  // 【Spring Boot】依赖注入注解
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;  // 【Spring Boot】服务层注解

import com.example.houduan.entity.User;  // 用户实体类
import com.example.houduan.entity.UserStatus;  // 用户状态枚举
import com.example.houduan.repository.UserRepository;  // 用户仓储接口


@Service
public class UserService {
    @Autowired 
    private UserRepository userRepository;

    // 根据ID查找用户
    public User findById(long id){
        Optional<User> userOptional = userRepository.findById(id);
        return userOptional.orElse(null);
    }

    // 根据用户名查找用户  
    public User findByUsername(String username){
        Optional<User> userOptional = userRepository.findByUsername(username);
        return userOptional.orElse(null);
    }

    // 根据邮箱查找用户
    public User findByEmail(String email){
        Optional<User> userOptional = userRepository.findByEmail(email);
        return userOptional.orElse(null);
    }

    // 根据用户名或邮箱查找用户（登录时用）
    public User findByUsernameOrEmail(String usernameOrEmail){
        Optional<User> userOptional = userRepository.findByUsernameOrEmail(usernameOrEmail);
        return userOptional.orElse(null);
    }

//----------------------------------------------------------------------------------------------

    // 保存用户（新增或更新）
    public User saveUser(User user) {
        // 检查必填字段
        validateRequiredFields(user);

        // 检查用户名和邮箱必须唯一，仅在新增时检查
        if (user.getId() == null) {
            if (userRepository.existsByUsername(user.getUsername())) {
                throw new IllegalArgumentException("用户名已存在：" + user.getUsername());
            }
            if (userRepository.existsByEmail(user.getEmail())) {
                throw new IllegalArgumentException("邮箱已存在：" + user.getEmail());
            }
        }
        
        return userRepository.save(user);  // 调用 Repository 层保存
    }

    // 验证必填字段
    private void validateRequiredFields(User user) {
        if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
            throw new IllegalArgumentException("用户名不能为空");
        }

        if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("邮箱地址不能为空");
        }

        if (user.getPassword() == null || user.getPassword().trim().isEmpty()) {
            throw new IllegalArgumentException("密码不能为空");
        }

        if (user.getRole() == null) {
            throw new IllegalArgumentException("用户角色不能为空");
        }
    
        if (user.getStatus() == null) {
            throw new IllegalArgumentException("账户状态不能为空");
        }
    }

    // 删除用户
    public void deleteUser(Long id){
        userRepository.deleteById(id);
    }

//----------------------------------------------------------------------------------------------

    // 检查用户名是否已存在
    public boolean existsByUsername(String username){
       return userRepository.existsByUsername(username);
    }

    // 检查邮箱是否已存在  
    public boolean existsByEmail(String email){
        return userRepository.existsByEmail(email);
    }

    // 验证用户密码（登录时用）
    public boolean validatePassword(String rawPassword, String encodedPassword){
        // TODO: 需要添加PasswordEncoder依赖来实现密码验证
        // return passwordEncoder.matches(rawPassword, encodedPassword);
        return true; // 临时返回值，防止编译错误
    }

    // 更新用户个人信息
    public User updateProfile(Long userId, String realName, String avatarUrl){
        User user = findById(userId);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在，ID：" + userId);
        }
        
        user.setRealName(realName);
        user.setAvatarUrl(avatarUrl);
        
        return userRepository.save(user);
    }

    // 修改用户密码
    public void changePassword(Long userId, String currentPassword, String newPassword){
        User user = findById(userId);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在，ID：" + userId);
        }
        
        // TODO: 需要添加PasswordEncoder来验证当前密码和加密新密码
        // if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
        //     throw new IllegalArgumentException("当前密码错误");
        // }
        // user.setPassword(passwordEncoder.encode(newPassword));
        
        // 临时实现，直接设置新密码（实际项目中不应该这样做）
        user.setPassword(newPassword);
        userRepository.save(user);
    }

    // 更新最后登录时间
    public void updateLastLoginTime(Long userId){
        User user = findById(userId);
        if (user != null) {
            user.setLastLoginAt(java.time.LocalDateTime.now());
            userRepository.save(user);
        }
    }

    // 启用/禁用用户账户（管理员功能）
    public void updateUserStatus(Long userId, UserStatus status){
        User user = findById(userId);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在，ID：" + userId);
        }
        
        user.setStatus(status);
        userRepository.save(user);
    }

    // 分页查询用户列表（管理员功能）
    public Page<User> findUsers(String keyword, Pageable pageable){
        if (keyword == null || keyword.trim().isEmpty()) {
            return userRepository.findAll(pageable);
        }
        return userRepository.findByKeyword(keyword, pageable);
    }

    // 统计用户总数
    public long countUsers(){
        return userRepository.count();
    }

    // 统计活跃用户数
    public long countActiveUsers(){
        return userRepository.countByStatus(UserStatus.ACTIVE);
    }

    //--------------------------------------邮箱验证部分--------------------------------------------
    @Autowired
    private StringRedisTemplate redisTemplate;

    private static final long EXPIRE_TIME = 5;
        //储存邮箱:验证码
    public void saveEmailVerifyCode(String email, String code){
        redisTemplate.opsForValue().set(email, code, EXPIRE_TIME, TimeUnit.MINUTES);
    }

    //获取验证码
    public String getEmail(String email){
        return redisTemplate.opsForValue().get(email);
    }

    //设置验证码状态
    public void verifyUserStatusByEmail(String email) {
    User user = userRepository.findByEmail(email)
        .orElseThrow(() -> new IllegalArgumentException("未找到邮箱对应的用户: " + email));
    user.setStatus(UserStatus.ACTIVE);
    userRepository.save(user);
}


    //检查验证状态，输入email返回用户状态
    public String checkStatus(String email){
        Optional<User> data = userRepository.findByEmail(email);
        if (data.isPresent()) {
            return data.get().getStatus().toString();  // 返回用户状态
        }
        else{
            return "没有找到该邮箱";
        }
        
    } 
}
