# Bài tập Chương 3: Quản lý phương tiện giao thông (OOP trong Java)

## Chạy chương trình
Yêu cầu JDK 17 trở lên.
```bash
./run.sh
```
Hoặc chạy thủ công:
```bash
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out main.Main
```
Khi khởi động, chương trình nạp sẵn 6 phương tiện mẫu để có dữ liệu thử ngay.

## Cấu trúc Package
```
src/
├── model/                 Lớp dữ liệu
│   ├── Vehicle.java       Lớp cha trừu tượng (abstract)
│   ├── Maintainable.java  Interface bảo dưỡng
│   ├── Car.java           Ô tô       extends Vehicle implements Maintainable
│   ├── Motorcycle.java    Xe máy     extends Vehicle implements Maintainable
│   ├── Bus.java           Xe buýt    extends Vehicle implements Maintainable
│   └── Bicycle.java       Xe đạp     extends Vehicle (không bảo dưỡng định kỳ)
├── service/
│   └── VehicleManager.java  Thêm, tìm, xóa, duyệt danh sách List<Vehicle>
├── util/
│   ├── InputHelper.java     Nhập liệu có kiểm tra, tự yêu cầu nhập lại
│   └── ConsoleTable.java    In bảng danh sách
└── main/
    └── Main.java            Menu chương trình
```

## Sơ đồ lớp (Class Diagram)
```mermaid
classDiagram
    class Vehicle {
        <<abstract>>
        -String id
        -String name
        -String manufacturer
        -int year
        #Vehicle(id, name, manufacturer, year)
        +move()* void
        +getType()* String
        #getExtraInfo()* String
        +displayInfo() void
        +getAge() int
        +getter/setter()
    }
    class Maintainable {
        <<interface>>
        +getMaintenanceIntervalKm() int
        +estimateMaintenanceCost() long
        +getMaintenanceChecklist() String
    }
    class Car {
        -int seats
        -String fuelType
    }
    class Motorcycle {
        -int engineCapacity
    }
    class Bus {
        -int capacity
        -String route
    }
    class Bicycle {
        -String bikeType
        -int gears
    }
    class VehicleManager {
        -List~Vehicle~ vehicles
        +add(Vehicle) boolean
        +findById(String) Vehicle
        +removeById(String) boolean
        +getAll() List~Vehicle~
        +moveAll() void
        +printMaintenanceSchedule() void
    }
    Vehicle <|-- Car
    Vehicle <|-- Motorcycle
    Vehicle <|-- Bus
    Vehicle <|-- Bicycle
    Maintainable <|.. Car
    Maintainable <|.. Motorcycle
    Maintainable <|.. Bus
    VehicleManager o-- Vehicle
```

## Đáp ứng từng yêu cầu của đề

### 1. Thiết kế lớp và đóng gói (Encapsulation)
- `Vehicle` có 4 thuộc tính `private`: mã, tên, hãng, năm sản xuất. Không có thuộc tính `public` nào.
- Constructor có tham số, kèm getter/setter cho mọi thuộc tính.
- **Setter có kiểm tra dữ liệu**: không cho để trống, năm sản xuất phải từ 1886 đến năm hiện tại, số lượng phải lớn hơn 0. Đây là lợi ích thật của đóng gói: đối tượng không bao giờ rơi vào trạng thái sai.
- `VehicleManager.getAll()` trả về danh sách **chỉ đọc**, bên ngoài không sửa trực tiếp được.

### 2. Kế thừa
- 4 lớp con `Car`, `Motorcycle`, `Bus`, `Bicycle` dùng `extends Vehicle`. Mỗi lớp có thuộc tính riêng.
- Constructor lớp con gọi `super(...)` để khởi tạo phần chung, rồi dùng `this` gán phần riêng.
- **Không lặp mã**: `displayInfo()`, `getAge()`, `toString()` và các hàm kiểm tra dữ liệu chỉ viết một lần ở `Vehicle`. Lớp con chỉ bổ sung phần riêng qua `getExtraInfo()`.

### 3. Đa hình (Polymorphism)
- Danh sách khai báo kiểu lớp cha: `List<Vehicle> vehicles`.
- `VehicleManager.moveAll()` gọi `v.move()` qua biến kiểu `Vehicle`. **Đa hình động (Dynamic Binding)**: lúc biên dịch, Java chỉ biết `v` là `Vehicle`; lúc chạy, JVM xem đối tượng thực tế là `Car`, `Bus`... để gọi đúng phiên bản `move()` của lớp đó. Màn hình in thêm tên lớp thực tế (`thực thể lớp Car`) để thấy rõ cơ chế này.
- `displayInfo()` ở lớp cha gọi `getType()` và `getExtraInfo()` (lớp con ghi đè), nên cũng là đa hình.
- **Ép kiểu đối tượng (downcasting)**: `printMaintenanceSchedule()` kiểm tra `v instanceof Maintainable`, rồi ép `(Maintainable) v` để gọi phương thức của interface.

### 4. Trừu tượng (Abstraction)
- `Vehicle` là `abstract class`, không thể `new Vehicle(...)`.
- Có `public abstract void move();`, cùng `getType()` và `getExtraInfo()` cũng là phương thức trừu tượng. Mọi lớp con bắt buộc phải cài đặt, nếu không sẽ lỗi biên dịch.
- Interface `Maintainable` có 3 phương thức. Chỉ **các lớp phù hợp** (có động cơ: `Car`, `Motorcycle`, `Bus`) mới triển khai. `Bicycle` thì không, để minh họa interface dùng cho một "khả năng" mà chỉ một số lớp có.

**Abstract class hay Interface?**
| | Abstract class `Vehicle` | Interface `Maintainable` |
|---|---|---|
| Quan hệ | "là một" (Car **là một** Vehicle) | "có khả năng" (Car **có thể** bảo dưỡng) |
| Thuộc tính | Có (id, name...) | Không có thuộc tính đối tượng |
| Kế thừa | Mỗi lớp chỉ `extends` được 1 lớp | Có thể `implements` nhiều interface |

### 5. Package
4 package `model`, `service`, `util`, `main`, mỗi package một vai trò, không dồn chung một chỗ.

### 6. Chương trình chính
| Menu | Chức năng |
|---|---|
| 1 | Thêm phương tiện (chọn loại, kiểm tra trùng mã, kiểm tra dữ liệu nhập) |
| 2 | Hiển thị danh sách dạng bảng |
| 3 | Tìm kiếm theo mã (không phân biệt hoa thường) |
| 4 | Xóa phương tiện (có xác nhận y/n) |
| 5 | Hiển thị thông tin di chuyển qua đa hình |
| 6 | Lịch bảo dưỡng: interface và ép kiểu |
| 0 | Thoát |
