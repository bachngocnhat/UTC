package main;

import java.time.Year;
import java.util.NoSuchElementException;

import model.Bicycle;
import model.Bus;
import model.Car;
import model.Motorcycle;
import model.Vehicle;
import service.VehicleManager;
import util.ConsoleTable;
import util.InputHelper;

public class Main {

    private final VehicleManager manager = new VehicleManager();

    public static void main(String[] args) {
        Main app = new Main();
        app.loadSampleData();
        try {
            app.run();
        } catch (NoSuchElementException e) {
            System.out.println("\nHết dữ liệu nhập. Kết thúc chương trình.");
        }
    }

    private void run() {
        while (true) {
            printMenu();
            int choice = InputHelper.readInt("Chọn chức năng: ", 0, 6);
            System.out.println();
            switch (choice) {
                case 1 -> addVehicle();
                case 2 -> showAll();
                case 3 -> searchById();
                case 4 -> deleteVehicle();
                case 5 -> showMovement();
                case 6 -> showMaintenance();
                case 0 -> {
                    System.out.println("Tạm biệt!");
                    return;
                }
                default -> System.out.println("Lựa chọn không hợp lệ.");
            }
        }
    }

    private void printMenu() {
        System.out.println("\n========== QUẢN LÝ PHƯƠNG TIỆN GIAO THÔNG ==========");
        System.out.println(" 1. Thêm phương tiện");
        System.out.println(" 2. Hiển thị danh sách");
        System.out.println(" 3. Tìm kiếm theo mã");
        System.out.println(" 4. Xóa phương tiện");
        System.out.println(" 5. Hiển thị thông tin di chuyển (đa hình)");
        System.out.println(" 6. Lịch bảo dưỡng (interface Maintainable)");
        System.out.println(" 0. Thoát");
        System.out.println("====================================================");
    }

    // ============================ 1. Thêm ============================
    private void addVehicle() {
        System.out.println("--- THÊM PHƯƠNG TIỆN ---");
        String type = InputHelper.readChoice("Chọn loại: ", "Ô tô", "Xe máy", "Xe buýt", "Xe đạp");

        String id = InputHelper.readString("Mã phương tiện: ");
        if (manager.existsById(id)) {
            System.out.println("=> Mã " + id.toUpperCase() + " đã tồn tại, không thể thêm.");
            return;
        }
        String name = InputHelper.readString("Tên phương tiện: ");
        String manufacturer = InputHelper.readString("Hãng sản xuất: ");
        int year = InputHelper.readInt("Năm sản xuất: ", 1886, Year.now().getValue());

        Vehicle vehicle = switch (type) {
            case "Ô tô" -> new Car(id, name, manufacturer, year,
                    InputHelper.readInt("Số chỗ ngồi: ", 2, 50),
                    InputHelper.readChoice("Loại nhiên liệu: ", "Xăng", "Dầu", "Điện"));
            case "Xe máy" -> new Motorcycle(id, name, manufacturer, year,
                    InputHelper.readInt("Dung tích xi-lanh (cc): ", 50, 2000));
            case "Xe buýt" -> new Bus(id, name, manufacturer, year,
                    InputHelper.readInt("Sức chứa (hành khách): ", 10, 150),
                    InputHelper.readString("Tuyến đường: "));
            default -> new Bicycle(id, name, manufacturer, year,
                    InputHelper.readChoice("Loại xe đạp: ", "Đường phố", "Địa hình", "Thể thao"),
                    InputHelper.readInt("Số líp: ", 1, 30));
        };

        manager.add(vehicle);
        System.out.println("=> Đã thêm: " + vehicle);
    }

    // ============================ 2. Hiển thị ============================
    private void showAll() {
        System.out.println("--- DANH SÁCH PHƯƠNG TIỆN ---");
        if (manager.isEmpty()) {
            System.out.println("Danh sách trống.");
            return;
        }
        ConsoleTable.printVehicles(manager.getAll());
    }

    // ============================ 3. Tìm kiếm ============================
    private void searchById() {
        String id = InputHelper.readString("Nhập mã cần tìm: ");
        Vehicle found = manager.findById(id);
        if (found == null) {
            System.out.println("=> Không tìm thấy phương tiện có mã " + id.toUpperCase());
            return;
        }
        System.out.println("=> Tìm thấy (" + found.getAge() + " năm tuổi):");
        ConsoleTable.printHeader();
        found.displayInfo();
    }

    // ============================ 4. Xóa ============================
    private void deleteVehicle() {
        String id = InputHelper.readString("Nhập mã cần xóa: ");
        Vehicle found = manager.findById(id);
        if (found == null) {
            System.out.println("=> Không tìm thấy phương tiện có mã " + id.toUpperCase());
            return;
        }
        if (InputHelper.confirm("Xác nhận xóa " + found + "?")) {
            manager.removeById(id);
            System.out.println("=> Đã xóa " + found);
        } else {
            System.out.println("=> Đã hủy thao tác xóa.");
        }
    }

    // ============================ 5. Đa hình ============================
    private void showMovement() {
        System.out.println("--- THÔNG TIN DI CHUYỂN (gọi move() qua tham chiếu Vehicle) ---");
        if (manager.isEmpty()) {
            System.out.println("Danh sách trống.");
            return;
        }
        manager.moveAll();
    }

    // ============================ 6. Interface ============================
    private void showMaintenance() {
        System.out.println("--- LỊCH BẢO DƯỠNG ---");
        if (manager.isEmpty()) {
            System.out.println("Danh sách trống.");
            return;
        }
        manager.printMaintenanceSchedule();
    }

    // ============================ Dữ liệu mẫu ============================
    private void loadSampleData() {
        manager.add(new Car("OT01", "Vios", "Toyota", 2021, 5, "Xăng"));
        manager.add(new Car("OT02", "VF8", "VinFast", 2023, 5, "Điện"));
        manager.add(new Motorcycle("XM01", "Wave Alpha", "Honda", 2020, 110));
        manager.add(new Motorcycle("XM02", "Exciter 155", "Yamaha", 2022, 155));
        manager.add(new Bus("XB01", "Universe", "Hyundai", 2019, 45, "Cầu Giấy - Hà Đông"));
        manager.add(new Bicycle("XD01", "Escape 3", "Giant", 2024, "Đường phố", 21));
    }
}
