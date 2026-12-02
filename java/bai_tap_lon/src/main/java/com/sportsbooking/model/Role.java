package com.sportsbooking.model;

/*
 * ============================================================================
 * Role: VAI TRÒ CỦA TÀI KHOẢN
 * ============================================================================
 * enum = kiểu dữ liệu chỉ có một số giá trị cố định (giống union type
 * 'ADMIN' | 'OWNER' | 'USER' trong TypeScript).
 *
 * Tên ADMIN, OWNER, USER phải GIỐNG HỆT giá trị ENUM của cột users.role trong MySQL,
 * vì UserDao dùng Role.valueOf("OWNER") để đổi chữ đọc từ CSDL thành Role.OWNER.
 *
 * Ai dùng?
 *   - User.java    : mỗi User có một Role.
 *   - UserDao.java : đọc cột role → Role.valueOf(...).
 *   - UserSession  : requireRole(Role.ADMIN) để kiểm tra quyền.
 *   - MainFrame    : switch (user.getRole()) để hiện menu theo vai trò.
 * ============================================================================
 */
public enum Role {
    // Mỗi giá trị gọi constructor Role(String displayName) bên dưới, truyền vào tên tiếng Việt
    ADMIN("Quản trị viên"),
    OWNER("Chủ sân"),
    USER("Người chơi");

    // Mỗi giá trị enum mang theo một chuỗi tiếng Việt để hiện trên giao diện
    private final String displayName;

    // Constructor của enum: Java tự gọi khi tạo 3 giá trị ở trên, ta không gọi bằng tay
    Role(String displayName) {
        this.displayName = displayName;   // this.displayName = thuộc tính; displayName = tham số truyền vào
    }

    /** Tên tiếng Việt, ví dụ Role.OWNER.getDisplayName() trả về "Chủ sân". */
    public String getDisplayName() {
        return displayName;
    }
}
