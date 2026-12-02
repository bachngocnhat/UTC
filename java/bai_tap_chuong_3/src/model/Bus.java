package model;

public class Bus extends Vehicle implements Maintainable {

    private int capacity;   // Sức chứa (số hành khách)
    private String route;   // Tuyến đường

    public Bus(String id, String name, String manufacturer, int year, int capacity, String route) {
        super(id, name, manufacturer, year);
        this.capacity = requirePositive(capacity, "Sức chứa");
        this.route = requireNotBlank(route, "Tuyến đường");
    }

    @Override
    public void move() {
        System.out.println("Xe buýt " + getName() + " chạy theo tuyến " + route
                + ", dừng đón trả khách tại các điểm dừng, chở tối đa " + capacity + " khách.");
    }

    @Override
    public String getType() {
        return "Xe buýt";
    }

    @Override
    protected String getExtraInfo() {
        return "Sức chứa: " + capacity + ", Tuyến: " + route;
    }

    @Override
    public int getMaintenanceIntervalKm() {
        return 15_000;
    }

    @Override
    public long estimateMaintenanceCost() {
        return 2_000_000 + capacity * 20_000L; // Xe càng lớn, chi phí càng cao
    }

    @Override
    public String getMaintenanceChecklist() {
        return "Thay dầu, kiểm tra phanh hơi, cửa tự động, điều hòa, lốp";
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = requirePositive(capacity, "Sức chứa");
    }

    public String getRoute() {
        return route;
    }

    public void setRoute(String route) {
        this.route = requireNotBlank(route, "Tuyến đường");
    }
}
