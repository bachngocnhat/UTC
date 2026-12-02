# Học Java Backend — Mục tiêu: hệ thống ngân hàng cơ bản

## Giai đoạn 1: Java Core (3–4 tuần)

Môi trường: JDK 17 (Zulu) đã cài sẵn. Chạy một file bằng `java TenFile.java`, chưa cần Maven/Gradle.

| Tuần | Bài | Nội dung | Bài tập hướng ngân hàng | Xong |
|---|---|---|---|---|
| 1 | 01 | Cấu trúc chương trình, kiểu dữ liệu, biến, String, if/switch, vòng lặp | Tính lãi tiết kiệm theo tháng | [ ] |
| 1 | 02 | Method, mảng, `static`, phạm vi biến, `BigDecimal` | Tính lãi bằng `BigDecimal`, so sánh với `double` | [ ] |
| 2 | 03 | Class & object, constructor, encapsulation, `this` | Class `BankAccount` (deposit/withdraw) | [ ] |
| 2 | 04 | Kế thừa, interface, abstract, đa hình | `SavingsAccount`, `CheckingAccount` | [ ] |
| 2 | 05 | `enum`, `record`, `equals/hashCode`, `toString` | `TransactionType`, `Transaction` record | [ ] |
| 3 | 06 | Collections: `List`, `Map`, `Set`; Generics | Quản lý nhiều tài khoản theo số tài khoản | [ ] |
| 3 | 07 | Exception: checked/unchecked, custom exception | `InsufficientFundsException` | [ ] |
| 3 | 08 | `Optional`, `null` safety | Tìm tài khoản an toàn | [ ] |
| 4 | 09 | Lambda, Stream API | Sao kê, lọc giao dịch, tổng tiền | [ ] |
| 4 | 10 | **Dự án tổng kết**: Bank Console App | Mở TK, nạp, rút, chuyển khoản, sao kê | [ ] |

## Cách học mỗi bài
1. Vào thư mục `bai_xx_...`, đọc `BAI-xx.md` (có bảng so sánh với JS/TS).
2. Chạy file ví dụ, sửa thử và quan sát kết quả.
3. Làm `BaiTap.java` (các chỗ `TODO`), chạy để tự kiểm tra.
4. Gửi code cho Claude review.
