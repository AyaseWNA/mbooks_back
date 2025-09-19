package com.example.houduan.repository;

import com.example.houduan.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;  // 【Spring Boot】JPA数据访问接口
import org.springframework.stereotype.Repository;  // 【Spring Boot】组件标注注解

import java.util.List;  // 【Java标准】集合类
import java.util.Optional;  // 【Java 8】可选类型

/**
 * BookRepository接口 - 数据访问层
 * 
 * 【Spring Boot特性】：
 * 1. @Repository注解 - Spring Boot会自动扫描并管理这个组件
 * 2. JpaRepository接口 - Spring Boot提供的数据访问"万能接口"
 * 3. 方法名查询 - Spring Boot根据方法名自动生成SQL
 */
@Repository  // 【Spring Boot注解】告诉Spring这是数据访问层组件
public interface BookRepository extends JpaRepository<Book, Long> {
    // 【Spring Boot特性】继承JpaRepository<实体类, 主键类型>
    
    /*
     * 【Spring Boot魔法】继承JpaRepository后自动获得的方法：
     * 
     * save(Book book)           - 保存或更新图书
     * findById(Long id)         - 根据ID查找，返回Optional<Book>
     * findAll()                 - 查找所有图书，返回List<Book>
     * deleteById(Long id)       - 根据ID删除图书
     * count()                   - 统计图书总数
     * existsById(Long id)       - 检查ID是否存在
     * 
     * 这些方法无需编写实现代码，Spring Boot会自动生成！
     */
    
    // 【Spring Boot方法名查询】根据ISBN查找图书
    // Spring Boot会自动解析方法名并生成SQL：SELECT * FROM books WHERE isbn = ?
    Optional<Book> findByIsbn(String isbn);
    
    // 【Spring Boot方法名查询】根据书名模糊查询
    // 方法名规则：findBy + 字段名 + Containing
    // 自动生成SQL：SELECT * FROM books WHERE title LIKE '%?%'
    List<Book> findByTitleContaining(String title);
    
    // 【Spring Boot方法名查询】根据作者模糊查询
    // 自动生成SQL：SELECT * FROM books WHERE author LIKE '%?%'
    List<Book> findByAuthorContaining(String author);
    
    // 【Spring Boot方法名查询】检查ISBN是否存在
    // 方法名规则：existsBy + 字段名
    // 自动生成SQL：SELECT COUNT(*) > 0 FROM books WHERE isbn = ?
    boolean existsByIsbn(String isbn);
}