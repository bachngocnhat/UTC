package model;

/**
 * Xe đạp không có động cơ nên KHÔNG triển khai Maintainable.
 * Dùng để minh họa: không phải lớp con nào cũng phù hợp với mọi interface.
 */
public class Bicycle extends Vehicle {

    private String bikeType; // Đường phố, Địa hình, Thể thao
    private int gears;       // Số líp

    public Bicycle(String id, String name, String manufacturer, int year, String bikeType, int gears) {
        super(id, name, manufacturer, year);
        this.bikeType = requireNotBlank(bikeType, "Loại xe đạp");
        this.gears = requirePositive(gears, "Số líp");
    }

    @Override
    public void move() {
        System.out.println("Xe đạp " + getName() + " di chuyển bằng sức đạp của người lái, "
                + gears + " líp, không tốn nhiên liệu.");
    }

    @Override
    public String getType() {
        return "Xe đạp";
    }

    @Override
    protected String getExtraInfo() {
        return "Loại: " + bikeType + ", Số líp: " + gears;
    }

    public String getBikeType() {
        return bikeType;
    }

    public void setBikeType(String bikeType) {
        this.bikeType = requireNotBlank(bikeType, "Loại xe đạp");
    }

    public int getGears() {
        return gears;
    }

    public void setGears(int gears) {
        this.gears = requirePositive(gears, "Số líp");
    }
}
