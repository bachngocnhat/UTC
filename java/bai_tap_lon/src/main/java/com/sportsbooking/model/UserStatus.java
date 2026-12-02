package com.sportsbooking.model;

/*
 * ============================================================================
 * UserStatus: TRẠNG THÁI TÀI KHOẢN
 * ============================================================================
 * Khớp với cột users.status trong MySQL.
 * Quy tắc BR03: chỉ tài khoản ACTIVE mới đăng nhập được.
 *
 * Ai dùng?
 *   - UserDao     : đọc cột status → UserStatus.valueOf(...).
 *   - AuthService : switch (user.getStatus()) để chặn PENDING, REJECTED, LOCKED khi đăng nhập.
 * Cách viết giống hệt Role.java, xem chú thích chi tiết ở file đó.
 * ============================================================================
 */
public enum UserStatus {
    PENDING("Chờ duyệt"),      // Chủ sân mới đăng ký, chờ ADMIN duyệt
    ACTIVE("Hoạt động"),       // Dùng bình thường
    REJECTED("Bị từ chối"),    // ADMIN không duyệt chủ sân
    LOCKED("Bị khóa");         // ADMIN khóa tài khoản

    private final String displayName;   // Tên tiếng Việt để hiển thị

    UserStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
