package util;

import java.util.List;

import model.Vehicle;

/** In danh sách phương tiện dạng bảng. */
public final class ConsoleTable {

    private static final String LINE = "-".repeat(110);

    private ConsoleTable() {
    }

    public static void printHeader() {
        System.out.println(LINE);
        System.out.printf("%-8s| %-10s| %-22s| %-12s| %-5s| %s%n",
                "Mã", "Loại", "Tên", "Hãng", "Năm", "Thông tin riêng");
        System.out.println(LINE);
    }

    public static void printVehicles(List<Vehicle> vehicles) {
        printHeader();
        for (Vehicle v : vehicles) {
            v.displayInfo(); // Đa hình: getType()/getExtraInfo() của từng lớp con
        }
        System.out.println(LINE);
        System.out.println("Tổng số: " + vehicles.size() + " phương tiện");
    }
}
