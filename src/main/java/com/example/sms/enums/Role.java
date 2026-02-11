package com.example.sms.enums;

/**
 * 用户角色枚举
 */
public enum Role {
    /**
     * 管理员
     */
    ADMIN("管理员"),

    /**
     * 教师
     */
    TEACHER("教师"),

    /**
     * 学生
     */
    STUDENT("学生");

    private final String description;

    Role(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
