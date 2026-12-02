package model;

public class Car extends Vehicle implements Maintainable {

    private int seats;
    private String fuelType; // Xăng, Dầu, Điện

    public Car(String id, String name, String manufacturer, int year, int seats, String fuelType) {
        super(id, name, manufacturer, year);
        this.seats = requirePositive(seats, "Số chỗ ngồi");
        this.fuelType = requireNotBlank(fuelType, "Loại nhiên liệu");
    }

    @Override
    public void move() {
        System.out.println("Ô tô " + getName() + " chạy trên đường bộ bằng 4 bánh, dùng nhiên liệu "
                + fuelType.toLowerCase() + ", chở tối đa " + seats + " người.");
    }

    @Override
    public String getType() {
        return "Ô tô";
    }

    @Override
    protected String getExtraInfo() {
        return "Số chỗ: " + seats + ", Nhiên liệu: " + fuelType;
    }

    @Override
    public int getMaintenanceIntervalKm() {
        return 10_000;
    }

    @Override
    public long estimateMaintenanceCost() {
        return isElectric() ? 600_000 : 1_200_000;
    }

    @Override
    public String getMaintenanceChecklist() {
        return isElectric()
                ? "Kiểm tra pin, phanh, lốp, hệ thống điện"
                : "Thay dầu máy, lọc gió, kiểm tra phanh, lốp";
    }

    private boolean isElectric() {
        return fuelType.equalsIgnoreCase("Điện");
    }

    public int getSeats() {
        return seats;
    }

    public void setSeats(int seats) {
        this.seats = requirePositive(seats, "Số chỗ ngồi");
    }

    public String getFuelType() {
        return fuelType;
    }

    public void setFuelType(String fuelType) {
        this.fuelType = requireNotBlank(fuelType, "Loại nhiên liệu");
    }
}
