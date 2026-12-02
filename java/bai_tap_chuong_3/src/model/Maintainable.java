package model;

/**
 * Interface cho các phương tiện có động cơ, cần bảo dưỡng định kỳ.
 * Xe đạp (Bicycle) không triển khai interface này.
 */
public interface Maintainable {

    /** Số km giữa hai lần bảo dưỡng. */
    int getMaintenanceIntervalKm();

    /** Chi phí bảo dưỡng ước tính (VND). */
    long estimateMaintenanceCost();

    /** Các hạng mục cần kiểm tra khi bảo dưỡng. */
    String getMaintenanceChecklist();
}
