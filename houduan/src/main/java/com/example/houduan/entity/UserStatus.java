package com.example.houduan.entity;

public enum UserStatus {
    ACTIVE("已激活"),
    DISABLED("已禁用"),
    PENDING("待验证"); // 待验证 

    private final String description;

    UserStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
