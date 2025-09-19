package com.example.houduan.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
//动态创建数据表
/**
 * Book实体类 - 对应数据库中的books表
 * 
 * 这个类使用了JPA注解来映射数据库表
 * JPA (Java Persistence API) 是Java中操作数据库的标准规范
 */
@Entity  // 告诉Spring这是一个数据库实体类
@Table(name = "books")  // 指定对应的数据库表名
public class Book {
    
    /**
     * 主键字段 - 每本书的唯一标识
     */
    @Id  // 标记这是主键
    @GeneratedValue(strategy = GenerationType.IDENTITY)  // 自动递增
    private Long id;
    
    /**
     * 书名字段
     */
    @Column(name = "title", nullable = false, length = 255)  // 列配置
    private String title;
    
    /**
     * 作者字段
     */
    @Column(name = "author", nullable = false, length = 255)
    private String author;
    
    /**
     * ISBN字段 - 国际标准书号，每本书都是唯一的
     */
    @Column(name = "isbn", unique = true, length = 20)  // unique=true 表示不能重复
    private String isbn;
    
    // 无参构造函数 - JPA要求必须有
    public Book() {
    }
    
    // 有参构造函数 - 方便创建对象
    public Book(String title, String author, String isbn) {
        this.title = title;
        this.author = author;
        this.isbn = isbn;
    }
    
    // Getter和Setter方法 - 用于访问和修改私有字段
    // 这是Java Bean的标准规范
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getAuthor() {
        return author;
    }
    
    public void setAuthor(String author) {
        this.author = author;
    }
    
    public String getIsbn() {
        return isbn;
    }
    
    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }
    
    // toString方法 - 方便打印和调试
    @Override
    public String toString() {
        return "Book{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", author='" + author + '\'' +
                ", isbn='" + isbn + '\'' +
                '}';
    }
}