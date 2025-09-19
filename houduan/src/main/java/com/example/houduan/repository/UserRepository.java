package com.example.houduan.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.houduan.entity.User;
import com.example.houduan.entity.UserStatus;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
        // 根据用户名查找
        Optional<User> findByUsername(String username);
        
        //通过id查找
        Optional<User> findById(long id);

        // 根据邮箱查找
        Optional<User> findByEmail(String email);
        
        // 根据用户名或邮箱查找
        @Query("SELECT u FROM User u WHERE u.username = :usernameOrEmail OR u.email = :usernameOrEmail")
        Optional<User> findByUsernameOrEmail(@Param("usernameOrEmail") String usernameOrEmail);
        
        // 检查用户名是否存在
        boolean existsByUsername(String username);
        
        // 检查邮箱是否存在
        boolean existsByEmail(String email);
        
        // 根据关键词搜索用户（用户名、邮箱、真实姓名）
        @Query("SELECT u FROM User u WHERE u.username LIKE %:keyword% OR u.email LIKE %:keyword% OR u.realName LIKE %:keyword%")
        Page<User> findByKeyword(@Param("keyword") String keyword, Pageable pageable);

        long countByStatus(UserStatus status);

        
        // 根据邮箱更新用户状态
        @Modifying
        @Query("UPDATE User u SET u.status = :status WHERE u.email = :email")
        int updateUserStatusByEmail(@Param("email") String email, @Param("status") UserStatus status);
}