package com.example.houduan.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;  // 【Spring Boot】依赖注入注解
import org.springframework.http.ResponseEntity;  // 【Spring Boot】HTTP响应实体
import org.springframework.web.bind.annotation.CrossOrigin;  // 【Spring Boot】跨域注解
import org.springframework.web.bind.annotation.PostMapping;  // 【Spring Boot】POST请求注解
import org.springframework.web.bind.annotation.RequestMapping;  // 【Spring Boot】请求映射注解
import org.springframework.web.bind.annotation.RestController;  // 【Spring Boot】REST控制器注解

import com.example.houduan.entity.Book;
import com.example.houduan.service.BookService;

/**
 * DataController类 - 数据管理控制器
 * 
 * 作用：提供手动数据初始化的API接口
 * 【手动控制】：您可以通过调用API来决定何时初始化测试数据
 */
@RestController  // 【Spring Boot注解】REST控制器
@RequestMapping("/api/data")  // 【Spring Boot注解】基础路径
@CrossOrigin(origins = "*")  // 【Spring Boot注解】允许跨域
public class DataController {
    
    @Autowired  // 【Spring Boot注解】依赖注入
    private BookService bookService;
    
    /**
     * 手动初始化测试数据
     * 【HTTP方法】：POST /api/data/init
     * 【前端调用】：axios.post('http://localhost:8080/api/data/init')
     * 【Postman测试】：POST http://localhost:8080/api/data/init
     */
    @PostMapping("/init")  // 【Spring Boot注解】处理POST请求
    public ResponseEntity<Map<String, Object>> initializeData() {
        try {
            // 检查是否已有数据
            long currentCount = bookService.countBooks();
            
            if (currentCount > 0) {
                return createResponse(false, "数据库中已有 " + currentCount + " 本图书，无需重复初始化", currentCount);
            }
            
            // 初始化测试数据
            int initializedCount = createTestBooks();
            
            return createResponse(true, "测试数据初始化成功，共添加 " + initializedCount + " 本图书", initializedCount);
            
        } catch (Exception e) {
            return createResponse(false, "初始化失败：" + e.getMessage(), 0);
        }
    }
    
    /**
     * 清空所有数据（谨慎使用）
     * 【HTTP方法】：POST /api/data/clear
     * 【前端调用】：axios.post('http://localhost:8080/api/data/clear')
     */
    @PostMapping("/clear")
    public ResponseEntity<Map<String, Object>> clearAllData() {
        try {
            long beforeCount = bookService.countBooks();
            
            if (beforeCount == 0) {
                return createResponse(false, "数据库中没有数据，无需清空", 0);
            }
            
            // 获取所有图书并删除
            bookService.getAllBooks().forEach(book -> bookService.deleteBook(book.getId()));
            
            long afterCount = bookService.countBooks();
            
            return createResponse(true, "已清空所有数据，删除了 " + (beforeCount - afterCount) + " 本图书", afterCount);
            
        } catch (Exception e) {
            return createResponse(false, "清空数据失败：" + e.getMessage(), null);
        }
    }
    
    /**
     * 重置数据（清空后重新初始化）
     * 【HTTP方法】：POST /api/data/reset
     * 【前端调用】：axios.post('http://localhost:8080/api/data/reset')
     */
    @PostMapping("/reset")
    public ResponseEntity<Map<String, Object>> resetData() {
        try {
            // 先清空数据
            long beforeCount = bookService.countBooks();
            if (beforeCount > 0) {
                bookService.getAllBooks().forEach(book -> bookService.deleteBook(book.getId()));
            }
            
            // 重新初始化
            int initializedCount = createTestBooks();
            
            return createResponse(true, "数据重置成功，删除了 " + beforeCount + " 本图书，重新添加了 " + initializedCount + " 本图书", initializedCount);
            
        } catch (Exception e) {
            return createResponse(false, "重置数据失败：" + e.getMessage(), null);
        }
    }
    
    
    /**
     * 创建测试图书数据
     * 【私有方法】：具体的数据创建逻辑
     */
    private int createTestBooks() {
        // 测试图书数据
        Book[] testBooks = {
            new Book("Java编程思想", "Bruce Eckel", "978-0131872486"),
            new Book("Spring Boot实战", "Craig Walls", "978-7115404671"),
            new Book("MySQL必知必会", "Ben Forta", "978-7115191120"),
            new Book("Vue.js权威指南", "张耀春", "978-7121307447"),
            new Book("算法导论", "Thomas H. Cormen", "978-0262033848"),
            new Book("设计模式", "Gang of Four", "978-0201633610"),
            new Book("深入理解Java虚拟机", "周志明", "978-7111421900"),
            new Book("HTTP权威指南", "David Gourley", "978-7115281487")
        };
        
        int successCount = 0;
        
        // 保存每本图书
        for (Book book : testBooks) {
            try {
                bookService.saveBook(book);
                successCount++;
                System.out.println("✓ 已添加图书：" + book.getTitle() + " - " + book.getAuthor());
            } catch (Exception e) {
                System.err.println("✗ 添加图书失败：" + book.getTitle() + " - " + e.getMessage());
            }
        }
        
        return successCount;
    }
    
    /**
     * 创建统一响应格式
     * 【辅助方法】：统一API响应格式
     */
    private ResponseEntity<Map<String, Object>> createResponse(boolean success, String message, Object data) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", success);
        response.put("message", message);
        response.put("data", data);
        return ResponseEntity.ok(response);
    }
}