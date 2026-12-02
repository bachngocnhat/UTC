package com.sportsbooking.model;

/*
 * ============================================================================
 * Theme: GIAO DIỆN SÁNG / TỐI (chức năng F09)
 * ============================================================================
 * Khớp với cột users.ui_theme trong MySQL. Mỗi người dùng lưu lựa chọn của mình,
 * lần đăng nhập sau sẽ mở đúng giao diện đó.
 *
 * Ai dùng?
 *   - User.java     : thuộc tính uiTheme.
 *   - UserDao       : đọc / ghi cột ui_theme.
 *   - ThemeManager  : apply(Theme.DARK) để đổi giao diện.
 *   - MainFrame     : nút "Giao diện tối / sáng".
 * Enum này không cần tên tiếng Việt nên chỉ liệt kê 2 giá trị.
 * ============================================================================
 */
public enum Theme {
    LIGHT,   // Sáng
    DARK     // Tối
}
