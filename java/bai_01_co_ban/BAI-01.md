# Bài 01 — Nền tảng: chương trình, kiểu dữ liệu, điều kiện, vòng lặp

## 1. Một chương trình Java trông như thế nào

```java
public class HelloBank {                       // Mọi code phải nằm trong class
    public static void main(String[] args) {   // Điểm bắt đầu chạy chương trình
        System.out.println("Xin chào Java!");  // ~ console.log
    }
}
```

Quy tắc khác với JS:
- **Tên file phải trùng tên class `public`**: `HelloBank.java` chứa `public class HelloBank`.
- Mọi câu lệnh kết thúc bằng `;` (không có ASI như JS).
- Không có code "lơ lửng" ngoài class. Mọi thứ là method hoặc field của một class.
- `main` là `static`: chạy được mà không cần tạo object.

**Chạy:**
```bash
java HelloBank.java        # Java 11+: compile + chạy 1 file trong 1 lệnh
```
Cách "truyền thống" (để hiểu bản chất):
```bash
javac HelloBank.java       # biên dịch ra HelloBank.class (bytecode)
java HelloBank             # JVM chạy bytecode
```
> Khác JS: Java **biên dịch trước**. Sai kiểu sẽ báo lỗi ngay lúc compile, không đợi đến lúc chạy.

## 2. Kiểu dữ liệu

### Kiểu nguyên thủy (primitive), lưu giá trị trực tiếp
| Kiểu | Kích thước | Ví dụ | Ghi chú |
|---|---|---|---|
| `int` | 32 bit | `int age = 25;` | khoảng ±2.1 tỷ, **không đủ cho số tiền VND lớn** |
| `long` | 64 bit | `long balance = 5_000_000_000L;` | hậu tố `L`, dùng `_` để dễ đọc |
| `double` | 64 bit | `double rate = 0.065;` | số thực, **có sai số** |
| `boolean` | | `boolean active = true;` | chỉ `true/false`, **không có truthy/falsy** |
| `char` | 16 bit | `char grade = 'A';` | nháy **đơn** |

(Còn có `byte`, `short`, `float`, ít dùng.)

### Kiểu tham chiếu (reference)
`String`, mảng, mọi class. Có thể là `null`.

### So sánh với JS/TS
| JS/TS | Java |
|---|---|
| `let x = 5` | `int x = 5;` hoặc `var x = 5;` (suy luận kiểu, chỉ dùng cho biến cục bộ) |
| `const x = 5` | `final int x = 5;` |
| `number` | `int`, `long`, `double`... phải chọn |
| `if (x)` với x là số/chuỗi | ❌ không hợp lệ, phải viết `if (x != 0)`, `if (!s.isEmpty())` |
| `===` | `==` cho primitive; **`.equals()` cho String/object** |
| `` `Xin chào ${name}` `` | `"Xin chào " + name` hoặc `String.format("Xin chào %s", name)` |

### ⚠️ Bẫy số 1: so sánh String
```java
String a = new String("VCB");
String b = "VCB";
a == b        // false: so sánh địa chỉ object
a.equals(b)   // true:  so sánh nội dung. LUÔN dùng cách này
```

### ⚠️ Bẫy số 2: chia số nguyên và sai số `double`
```java
int x = 7 / 2;            // 3 (không phải 3.5). int chia int ra int
double y = 7 / 2.0;       // 3.5
System.out.println(0.1 + 0.2);   // 0.30000000000000004
```
Vì thế **ngân hàng không dùng `double` cho tiền**. Bài 02 sẽ học `BigDecimal`.

### Ép kiểu
```java
long big = 100;              // int -> long: tự động (mở rộng)
int small = (int) 3_000_000_000L;  // long -> int: phải ép, CÓ THỂ TRÀN SỐ
int fromStr = Integer.parseInt("123");  // ~ parseInt trong JS
```

## 3. String hay dùng
```java
String name = "Nguyen Van A";
name.length();             // 12, là method chứ không phải property như JS
name.toUpperCase();
name.contains("Van");
name.substring(0, 6);      // "Nguyen"
name.split(" ");           // String[]
name.isBlank();            // true nếu rỗng hoặc chỉ có khoảng trắng
String.format("Số dư: %,d VND", 1500000L);  // "Số dư: 1,500,000 VND"
```
String là **bất biến** (immutable), giống JS.

## 4. Điều kiện

```java
if (balance >= amount) {
    // ...
} else if (balance > 0) {
    // ...
} else {
    // ...
}

// Toán tử 3 ngôi: giống JS
String status = balance > 0 ? "Có tiền" : "Hết tiền";

// switch expression (Java 14+), gọn hơn switch của JS, không cần break
String typeName = switch (accountType) {
    case "SAVINGS" -> "Tiết kiệm";
    case "CHECKING" -> "Thanh toán";
    default -> "Không rõ";
};
```

## 5. Vòng lặp
```java
for (int i = 1; i <= 12; i++) { ... }        // giống JS

String[] banks = {"VCB", "TCB", "MB"};
for (String bank : banks) { ... }            // ~ for...of trong JS

while (balance < target) { ... }
do { ... } while (cond);
// break / continue: giống JS
```

## 6. Nhập dữ liệu từ bàn phím (để làm app console)
```java
import java.util.Scanner;

Scanner sc = new Scanner(System.in);
System.out.print("Nhập số tiền: ");
long amount = sc.nextLong();
```

---

## Tóm tắt 5 điều cần nhớ
1. Mọi thứ nằm trong class, chương trình chạy từ `main`.
2. Phải khai báo kiểu, chọn đúng kiểu số (`long` cho số tiền nguyên, sau này dùng `BigDecimal`).
3. `if` chỉ nhận `boolean`, không có truthy/falsy.
4. So sánh String bằng `.equals()`.
5. `int / int` ra `int`; `double` có sai số.

## Thực hành
1. Chạy `HelloBank.java`, đọc từng dòng, sửa thử vài giá trị.
2. Làm `BaiTap01.java`: điền các chỗ `TODO`, chạy và so với kết quả mong đợi in sẵn.
