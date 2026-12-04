package com.sportsbooking.api.model;

/*
 * Vai trò tài khoản. Tên ADMIN, OWNER, USER phải giống hệt giá trị ENUM của cột users.role,
 * vì UserRepository dùng Role.valueOf("OWNER") để đổi chữ đọc từ CSDL thành Role.OWNER.
 * Khi trả JSON, Spring ghi enum thành chữ: "role": "OWNER".
 */
public enum Role {
    ADMIN("Quản trị viên"),
    OWNER("Chủ sân"),
    USER("Người chơi");

    private final String displayName;   // Tên tiếng Việt, để app hiển thị

    Role(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
