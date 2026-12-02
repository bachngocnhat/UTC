package com.sportsbooking.model;

import java.time.LocalDateTime;   // Kiểu ngày + giờ của Java (tương ứng DATETIME trong MySQL)

/*
 * ============================================================================
 * User: MỘT TÀI KHOẢN (một dòng trong bảng users)
 * ============================================================================
 * Đây là lớp "model": chỉ chứa dữ liệu, KHÔNG có SQL, KHÔNG có giao diện.
 * Giống khai báo type User = { id: number; username: string; ... } trong TypeScript.
 *
 * Mỗi thuộc tính ứng với một cột trong bảng users:
 *   cột snake_case (full_name)  ↔  thuộc tính camelCase (fullName)
 *
 * Dữ liệu đi như thế nào?
 *   MySQL (bảng users) → UserDao.mapRow() tạo đối tượng User và set từng thuộc tính
 *   → AuthService kiểm tra → UserSession giữ lại → MainFrame hiện tên, vai trò.
 * ============================================================================
 */
public class User {

    // private: chỉ lớp User đọc/ghi trực tiếp được. Lớp khác phải đi qua getter/setter bên dưới.
    // Đây là tính ĐÓNG GÓI (encapsulation) trong lập trình hướng đối tượng.
    private int id;                      // users.id           (khóa chính)
    private String username;             // users.username     (tên đăng nhập)
    private String passwordHash;         // users.password_hash (mật khẩu đã băm BCrypt, KHÔNG phải mật khẩu gốc)
    private String fullName;             // users.full_name
    private String phone;                // users.phone
    private String email;                // users.email        (có thể null)
    private Integer birthYear;           // users.birth_year   Dùng Integer (không phải int) vì int không chứa được null
    private String gender;               // users.gender       (MALE / FEMALE / OTHER hoặc null)
    private Role role;                   // users.role         → enum Role
    private UserStatus status;           // users.status       → enum UserStatus
    private String businessName;         // users.business_name (chỉ chủ sân có)
    private String statusReason;         // users.status_reason (lý do bị khóa / từ chối)
    private Theme uiTheme = Theme.LIGHT; // users.ui_theme     Giá trị mặc định là sáng
    private LocalDateTime createdAt;     // users.created_at

    /*
     * GETTER và SETTER
     * - getXxx(): đọc giá trị, ví dụ user.getFullName()
     * - setXxx(): gán giá trị, ví dụ user.setFullName("An")
     * Các cặp bên dưới đều giống nhau, chỉ khác tên thuộc tính.
     * IntelliJ tự sinh được: chuột phải → Generate → Getter and Setter.
     */
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }   // this.id = thuộc tính của đối tượng; id = tham số

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Integer getBirthYear() { return birthYear; }
    public void setBirthYear(Integer birthYear) { this.birthYear = birthYear; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public UserStatus getStatus() { return status; }
    public void setStatus(UserStatus status) { this.status = status; }

    public String getBusinessName() { return businessName; }
    public void setBusinessName(String businessName) { this.businessName = businessName; }

    public String getStatusReason() { return statusReason; }
    public void setStatusReason(String statusReason) { this.statusReason = statusReason; }

    public Theme getUiTheme() { return uiTheme; }
    public void setUiTheme(Theme uiTheme) { this.uiTheme = uiTheme; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    /**
     * toString(): Java tự gọi hàm này khi cần đổi đối tượng thành chữ,
     * ví dụ System.out.println(user) hoặc khi hiện User trong JComboBox.
     * @Override = ghi đè hàm toString() có sẵn của lớp cha Object.
     */
    @Override
    public String toString() {
        return fullName + " (" + username + ")";   // Ví dụ: "Nguyễn Văn An (chusan_level)"
    }
}
