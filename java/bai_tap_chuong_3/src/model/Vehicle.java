package model;

import java.time.Year;

/**
 * Lớp cha trừu tượng của mọi phương tiện.
 * - Đóng gói: các thuộc tính đều private, truy cập qua getter/setter có kiểm tra dữ liệu.
 * - Trừu tượng: move(), getType(), getExtraInfo() do từng lớp con tự cài đặt.
 */
public abstract class Vehicle {

    private static final int FIRST_CAR_YEAR = 1886; // Năm ra đời chiếc ô tô đầu tiên

    private String id;
    private String name;
    private String manufacturer;
    private int year;

    protected Vehicle(String id, String name, String manufacturer, int year) {
        this.id = requireNotBlank(id, "Mã phương tiện").toUpperCase();
        this.name = requireNotBlank(name, "Tên phương tiện");
        this.manufacturer = requireNotBlank(manufacturer, "Hãng sản xuất");
        this.year = validateYear(year);
    }

    // ===================== Phương thức trừu tượng =====================

    /** Mô tả cách phương tiện di chuyển. Mỗi lớp con bắt buộc cài đặt. */
    public abstract void move();

    /** Tên loại phương tiện (Ô tô, Xe máy, ...). */
    public abstract String getType();

    /** Thông tin riêng của lớp con, dùng khi hiển thị. */
    protected abstract String getExtraInfo();

    // ===================== Phương thức dùng chung =====================

    /** Hiển thị thông tin: phần chung viết 1 lần ở đây, phần riêng lấy từ lớp con. */
    public void displayInfo() {
        System.out.printf("%-8s| %-10s| %-22s| %-12s| %-5d| %s%n",
                id, getType(), name, manufacturer, year, getExtraInfo());
    }

    public int getAge() {
        return Year.now().getValue() - year;
    }

    @Override
    public String toString() {
        return getType() + " [" + id + " - " + name + "]";
    }

    // ===================== Getter / Setter =====================

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = requireNotBlank(id, "Mã phương tiện").toUpperCase();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = requireNotBlank(name, "Tên phương tiện");
    }

    public String getManufacturer() {
        return manufacturer;
    }

    public void setManufacturer(String manufacturer) {
        this.manufacturer = requireNotBlank(manufacturer, "Hãng sản xuất");
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = validateYear(year);
    }

    // ===================== Kiểm tra dữ liệu =====================

    protected static String requireNotBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " không được để trống");
        }
        return value.trim();
    }

    protected static int requirePositive(int value, String fieldName) {
        if (value <= 0) {
            throw new IllegalArgumentException(fieldName + " phải lớn hơn 0");
        }
        return value;
    }

    private static int validateYear(int year) {
        int currentYear = Year.now().getValue();
        if (year < FIRST_CAR_YEAR || year > currentYear) {
            throw new IllegalArgumentException(
                    "Năm sản xuất phải trong khoảng " + FIRST_CAR_YEAR + " - " + currentYear);
        }
        return year;
    }
}
