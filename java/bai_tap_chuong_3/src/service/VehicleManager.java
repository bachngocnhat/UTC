package service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import model.Maintainable;
import model.Vehicle;

/**
 * Quản lý danh sách phương tiện. Danh sách khai báo kiểu Vehicle (lớp cha)
 * nên chứa được mọi lớp con: Car, Motorcycle, Bus, Bicycle.
 */
public class VehicleManager {

    private final List<Vehicle> vehicles = new ArrayList<>();

    /** Thêm phương tiện. Trả về false nếu mã đã tồn tại. */
    public boolean add(Vehicle vehicle) {
        if (vehicle == null || existsById(vehicle.getId())) {
            return false;
        }
        vehicles.add(vehicle);
        return true;
    }

    /** Tìm theo mã (không phân biệt hoa thường). Không thấy thì trả về null. */
    public Vehicle findById(String id) {
        if (id == null) {
            return null;
        }
        for (Vehicle v : vehicles) {
            if (v.getId().equalsIgnoreCase(id.trim())) {
                return v;
            }
        }
        return null;
    }

    public boolean existsById(String id) {
        return findById(id) != null;
    }

    /** Xóa theo mã. Trả về true nếu xóa thành công. */
    public boolean removeById(String id) {
        Vehicle found = findById(id);
        return found != null && vehicles.remove(found);
    }

    /** Trả về bản chỉ đọc để bên ngoài không sửa trực tiếp danh sách. */
    public List<Vehicle> getAll() {
        return Collections.unmodifiableList(vehicles);
    }

    public boolean isEmpty() {
        return vehicles.isEmpty();
    }

    public int size() {
        return vehicles.size();
    }

    /**
     * ĐA HÌNH ĐỘNG (Dynamic Binding):
     * biến v có kiểu khai báo là Vehicle, nhưng lúc chạy JVM gọi move()
     * của đúng lớp thực tế (Car, Motorcycle, Bus hay Bicycle).
     */
    public void moveAll() {
        int index = 1;
        for (Vehicle v : vehicles) {
            System.out.printf("%d. [%s - thực thể lớp %s] ", index++, v.getId(), v.getClass().getSimpleName());
            v.move();
        }
    }

    /**
     * ÉP KIỂU ĐỐI TƯỢNG (downcasting):
     * kiểm tra bằng instanceof rồi ép Vehicle về Maintainable để gọi
     * các phương thức chỉ interface mới có.
     */
    public void printMaintenanceSchedule() {
        long totalCost = 0;
        for (Vehicle v : vehicles) {
            if (v instanceof Maintainable) {
                Maintainable m = (Maintainable) v;
                System.out.printf("- %-34s| %,7d km | %,11d VND | %s%n",
                        v.toString(), m.getMaintenanceIntervalKm(),
                        m.estimateMaintenanceCost(), m.getMaintenanceChecklist());
                totalCost += m.estimateMaintenanceCost();
            } else {
                System.out.printf("- %-34s| Không cần bảo dưỡng định kỳ (không có động cơ)%n", v.toString());
            }
        }
        System.out.printf("Tổng chi phí bảo dưỡng ước tính: %,d VND%n", totalCost);
    }
}
