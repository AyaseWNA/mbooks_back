package com.example.houduan.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;  // 【Spring Boot】依赖注入注解
import org.springframework.stereotype.Service;  // 【Spring Boot】服务层注解

import com.example.houduan.entity.Book;  // 【Java标准】集合类
import com.example.houduan.repository.BookRepository;  // 【Java 8】可选类型

/**
 * BookService类 - 业务逻辑层
 * 
 * 【设计模式】：三层架构
 * Controller层 -> Service层 -> Repository层
 * 
 * Service层的作用：
 * 1. 处理业务逻辑（比如验证、计算等）
 * 2. 调用Repository层进行数据操作
 * 3. 为Controller层提供业务方法
 */
@Service  // 【Spring Boot注解】告诉Spring这是业务逻辑层组件
public class BookService {
    
    // 【Spring Boot依赖注入】自动注入BookRepository
    @Autowired  // 【Spring Boot注解】自动装配，Spring会自动找到BookRepository的实现
    private BookRepository bookRepository;
    
    /**
     * 获取所有图书
     * 【业务逻辑】：直接返回所有图书，无需额外处理
     */
    public List<Book> getAllBooks() {
        return bookRepository.findAll();  // 调用Repository层方法
    }
    
    /**
     * 根据ID获取图书
     * 【业务逻辑】：如果找不到图书，返回null而不是Optional
     */
    public Book getBookById(Long id) {
        Optional<Book> bookOptional = bookRepository.findById(id);
        return bookOptional.orElse(null);  // 【Java 8】如果存在返回值，否则返回null
    }
    
    /**
     * 保存图书（新增或更新）
     * 【业务逻辑】：保存前进行数据验证
     */
    public Book saveBook(Book book) {
        // 【业务验证】检查必填字段
        if (book.getTitle() == null || book.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("书名不能为空");  // 【Java标准】抛出异常
        }
        if (book.getAuthor() == null || book.getAuthor().trim().isEmpty()) {
            throw new IllegalArgumentException("作者不能为空");
        }
        if (book.getIsbn() == null || book.getIsbn().trim().isEmpty()) {
            throw new IllegalArgumentException("ISBN不能为空");
        }
        
        // 【业务验证】检查ISBN是否重复（仅在新增时检查）
        if (book.getId() == null && bookRepository.existsByIsbn(book.getIsbn())) {
            throw new IllegalArgumentException("ISBN已存在：" + book.getIsbn());
        }
        
        return bookRepository.save(book);  // 调用Repository层保存
    }
    
    /**
     * 根据ID删除图书
     * 【业务逻辑】：删除前检查图书是否存在
     */
    public boolean deleteBook(Long id) {
        if (bookRepository.existsById(id)) {
            bookRepository.deleteById(id);
            return true;  // 删除成功
        }
        return false;  // 图书不存在
    }
    
    /**
     * 根据关键词搜索图书
     * 【业务逻辑】：在书名和作者中搜索，合并结果并去重
     */
    public List<Book> searchBooks(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllBooks();  // 如果关键词为空，返回所有图书
        }
        
        // 分别在书名和作者中搜索
        List<Book> titleResults = bookRepository.findByTitleContaining(keyword);
        List<Book> authorResults = bookRepository.findByAuthorContaining(keyword);
        
        // 【业务逻辑】合并结果并去重
        titleResults.addAll(authorResults);
        return titleResults.stream()  // 【Java 8】Stream API
                .distinct()  // 去重
                .toList();   // 转换为List
    }
    
    /**
     * 根据ISBN查找图书
     * 【业务逻辑】：直接调用Repository方法
     */
    public Book getBookByIsbn(String isbn) {
        Optional<Book> bookOptional = bookRepository.findByIsbn(isbn);
        return bookOptional.orElse(null);
    }
    
    /**
     * 统计图书总数
     * 【业务逻辑】：直接返回统计结果
     */
    public long countBooks() {
        return bookRepository.count();
    }
}