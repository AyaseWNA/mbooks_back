package com.example.houduan.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;  // 【Spring Boot】依赖注入注解
import org.springframework.http.HttpStatus;  // 【Spring Boot】HTTP状态码
import org.springframework.http.ResponseEntity;  // 【Spring Boot】HTTP响应实体
import org.springframework.web.bind.annotation.CrossOrigin;  // 【Spring Boot】跨域注解
import org.springframework.web.bind.annotation.DeleteMapping;  // 【Spring Boot】DELETE请求注解
import org.springframework.web.bind.annotation.GetMapping;  // 【Spring Boot】GET请求注解
import org.springframework.web.bind.annotation.PathVariable;  // 【Spring Boot】路径变量注解
import org.springframework.web.bind.annotation.PostMapping;  // 【Spring Boot】POST请求注解
import org.springframework.web.bind.annotation.PutMapping;  // 【Spring Boot】PUT请求注解
import org.springframework.web.bind.annotation.RequestBody;  // 【Spring Boot】请求体注解
import org.springframework.web.bind.annotation.RequestMapping;  // 【Spring Boot】请求映射注解
import org.springframework.web.bind.annotation.RequestParam;  // 【Spring Boot】请求参数注解
import org.springframework.web.bind.annotation.RestController;  // 【Spring Boot】REST控制器注解

import com.example.houduan.entity.Book;
import com.example.houduan.service.BookService;

/**
 * BookController类 - 控制器层（REST API）
 * 
 * 【设计模式】：MVC架构中的Controller层
 * 作用：
 * 1. 接收HTTP请求（GET、POST、PUT、DELETE）
 * 2. 调用Service层处理业务逻辑
 * 3. 返回JSON格式的响应给前端
 * 
 * 【RESTful API设计】：
 * GET /api/books        - 获取所有图书
 * GET /api/books/{id}   - 获取指定ID的图书
 * POST /api/books       - 新增图书
 * PUT /api/books/{id}   - 更新图书
 * DELETE /api/books/{id} - 删除图书
 */
@RestController  // 【Spring Boot注解】标记这是REST控制器，自动将返回值转为JSON
@RequestMapping("/api/books")  // 【Spring Boot注解】设置基础路径
@CrossOrigin(origins = "*")  // 【Spring Boot注解】允许跨域请求，支持Vue前端调用
public class BookController {
    
    // 【Spring Boot依赖注入】自动注入BookService
    @Autowired  // 【Spring Boot注解】自动装配
    private BookService bookService;
    
    /**
     * 获取所有图书
     * 【HTTP方法】：GET /api/books
     * 【前端调用】：axios.get('http://localhost:8080/api/books')
     */
    @GetMapping  // 【Spring Boot注解】处理GET请求
    public ResponseEntity<Map<String, Object>> getAllBooks() {
        try {
            List<Book> books = bookService.getAllBooks();
            return createSuccessResponse("获取图书列表成功", books);
        } catch (Exception e) {
            return createErrorResponse("获取图书列表失败：" + e.getMessage());
        }
    }
    
    /**
     * 根据ID获取图书
     * 【HTTP方法】：GET /api/books/{id}
     * 【前端调用】：axios.get('http://localhost:8080/api/books/1')
     */
    @GetMapping("/{id}")  // 【Spring Boot注解】路径变量
    public ResponseEntity<Map<String, Object>> getBookById(@PathVariable Long id) {
        // 【Spring Boot注解】@PathVariable 获取URL中的{id}参数
        try {
            Book book = bookService.getBookById(id);
            if (book != null) {
                return createSuccessResponse("获取图书成功", book);
            } else {
                return createErrorResponse("图书不存在，ID：" + id);
            }
        } catch (Exception e) {
            return createErrorResponse("获取图书失败：" + e.getMessage());
        }
    }
    
    /**
     * 新增图书
     * 【HTTP方法】：POST /api/books
     * 【前端调用】：axios.post('http://localhost:8080/api/books', {title: '书名', author: '作者', isbn: 'ISBN'})
     */
    @PostMapping  // 【Spring Boot注解】处理POST请求
    public ResponseEntity<Map<String, Object>> createBook(@RequestBody Book book) {
        // 【Spring Boot注解】@RequestBody 将JSON转换为Java对象
        try {
            Book savedBook = bookService.saveBook(book);
            return createSuccessResponse("图书添加成功", savedBook);
        } catch (IllegalArgumentException e) {
            return createErrorResponse("添加失败：" + e.getMessage());
        } catch (Exception e) {
            return createErrorResponse("添加图书失败：" + e.getMessage());
        }
    }
    
    /**
     * 更新图书
     * 【HTTP方法】：PUT /api/books/{id}
     * 【前端调用】：axios.put('http://localhost:8080/api/books/1', {title: '新书名', author: '新作者', isbn: '新ISBN'})
     */
    @PutMapping("/{id}")  // 【Spring Boot注解】处理PUT请求
    public ResponseEntity<Map<String, Object>> updateBook(@PathVariable Long id, @RequestBody Book book) {
        try {
            // 确保更新的是指定ID的图书
            book.setId(id);
            Book updatedBook = bookService.saveBook(book);
            return createSuccessResponse("图书更新成功", updatedBook);
        } catch (IllegalArgumentException e) {
            return createErrorResponse("更新失败：" + e.getMessage());
        } catch (Exception e) {
            return createErrorResponse("更新图书失败：" + e.getMessage());
        }
    }
    
    /**
     * 删除图书
     * 【HTTP方法】：DELETE /api/books/{id}
     * 【前端调用】：axios.delete('http://localhost:8080/api/books/1')
     */
    @DeleteMapping("/{id}")  // 【Spring Boot注解】处理DELETE请求
    public ResponseEntity<Map<String, Object>> deleteBook(@PathVariable Long id) {
        try {
            boolean deleted = bookService.deleteBook(id);
            if (deleted) {
                return createSuccessResponse("图书删除成功", null);
            } else {
                return createErrorResponse("图书不存在，无法删除，ID：" + id);
            }
        } catch (Exception e) {
            return createErrorResponse("删除图书失败：" + e.getMessage());
        }
    }
    
    /**
     * 搜索图书
     * 【HTTP方法】：GET /api/books/search?keyword=关键词
     * 【前端调用】：axios.get('http://localhost:8080/api/books/search?keyword=Java')
     */
    @GetMapping("/search")  // 【Spring Boot注解】处理GET请求
    public ResponseEntity<Map<String, Object>> searchBooks(@RequestParam String keyword) {
        // 【Spring Boot注解】@RequestParam 获取查询参数
        try {
            List<Book> books = bookService.searchBooks(keyword);
            return createSuccessResponse("搜索完成", books);
        } catch (Exception e) {
            return createErrorResponse("搜索失败：" + e.getMessage());
        }
    }
    
    /**
     * 统计图书数量
     * 【HTTP方法】：GET /api/books/count
     * 【前端调用】：axios.get('http://localhost:8080/api/books/count')
     */
    @GetMapping("/count")
    public ResponseEntity<Map<String, Object>> countBooks() {
        try {
            long count = bookService.countBooks();
            return createSuccessResponse("统计完成", count);
        } catch (Exception e) {
            return createErrorResponse("统计失败：" + e.getMessage());
        }
    }
    
    // ========== 辅助方法 ==========
    
    /**
     * 创建成功响应
     * 【统一响应格式】：{success: true, message: "消息", data: 数据}
     */
    private ResponseEntity<Map<String, Object>> createSuccessResponse(String message, Object data) {
        Map<String, Object> response = new HashMap<>();  // 【Java标准】HashMap
        response.put("success", true);
        response.put("message", message);
        response.put("data", data);
        return ResponseEntity.ok(response);  // 【Spring Boot】返回200状态码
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
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);  // 【Spring Boot】返回400状态码
    }
}