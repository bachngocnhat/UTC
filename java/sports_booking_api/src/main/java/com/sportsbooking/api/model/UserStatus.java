package com.sportsbooking.api.model;

/* Trạng thái tài khoản (cột users.status). BR03: chỉ ACTIVE mới đăng nhập được. */
public enum UserStatus {
    PENDING,    // Chủ sân chờ ADMIN duyệt
    ACTIVE,     // Hoạt động
    REJECTED,   // Bị từ chối
    LOCKED      // Bị khóa
}
