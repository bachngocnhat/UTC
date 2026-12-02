package model;

public class Motorcycle extends Vehicle implements Maintainable {

    private static final int SMALL_ENGINE_CC = 125;

    private int engineCapacity; // Dung tích xi-lanh (cc)

    public Motorcycle(String id, String name, String manufacturer, int year, int engineCapacity) {
        super(id, name, manufacturer, year);
        this.engineCapacity = requirePositive(engineCapacity, "Dung tích xi-lanh");
    }

    @Override
    public void move() {
        System.out.println("Xe máy " + getName() + " chạy bằng 2 bánh, động cơ " + engineCapacity
                + "cc, luồn lách linh hoạt trong phố.");
    }

    @Override
    public String getType() {
        return "Xe máy";
    }

    @Override
    protected String getExtraInfo() {
        return "Dung tích: " + engineCapacity + "cc";
    }

    @Override
    public int getMaintenanceIntervalKm() {
        return 3_000;
    }

    @Override
    public long estimateMaintenanceCost() {
        return engineCapacity <= SMALL_ENGINE_CC ? 150_000 : 350_000;
    }

    @Override
    public String getMaintenanceChecklist() {
        return "Thay nhớt, vệ sinh bugi, căng xích, kiểm tra phanh";
    }

    public int getEngineCapacity() {
        return engineCapacity;
    }

    public void setEngineCapacity(int engineCapacity) {
        this.engineCapacity = requirePositive(engineCapacity, "Dung tích xi-lanh");
    }
}
