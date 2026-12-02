// BÀI TẬP 01. Chạy: java BaiTap01.java
// Điền code vào các chỗ TODO. Không sửa hàm main.
// Khi tất cả đều PASS là bạn đã hoàn thành bài 01.

public class BaiTap01 {

    // ---------------------------------------------------------------
    // Bài 1: Định dạng số tiền VND có dấu phẩy ngăn cách hàng nghìn.
    //   formatVnd(1500000) -> "1,500,000 VND"
    //   formatVnd(0)       -> "0 VND"
    // Gợi ý: String.format với "%,d"
    // ---------------------------------------------------------------
    static String formatVnd(long amount) {
        // TODO
        return "";
    }

    // ---------------------------------------------------------------
    // Bài 2: Có được phép rút tiền không?
    //   - amount phải > 0
    //   - sau khi rút, số dư còn lại phải >= minBalance (số dư tối thiểu)
    // ---------------------------------------------------------------
    static boolean canWithdraw(long balance, long amount, long minBalance) {
        // TODO
        return false;
    }

    // ---------------------------------------------------------------
    // Bài 3: Đổi mã loại tài khoản sang tên tiếng Việt, KHÔNG phân biệt hoa thường
    // và bỏ khoảng trắng 2 đầu.
    //   "SAVINGS"  -> "Tiết kiệm"
    //   "checking" -> "Thanh toán"
    //   " Savings "-> "Tiết kiệm"
    //   mã khác hoặc null -> "Không rõ"
    // Gợi ý: switch expression, trim(), toUpperCase(). Nhớ xử lý null TRƯỚC.
    // ---------------------------------------------------------------
    static String accountTypeName(String code) {
        // TODO
        return "";
    }

    // ---------------------------------------------------------------
    // Bài 4: Gửi tiết kiệm lãi kép THEO THÁNG (lãi tháng = annualRate / 12).
    // Hỏi cần ít nhất bao nhiêu tháng để số tiền >= target?
    //   monthsToReachTarget(100_000_000, 0.06, 110_000_000) -> 20
    //   monthsToReachTarget(50_000_000,  0.12, 100_000_000) -> 70
    //   Nếu principal đã >= target -> 0
    // Gợi ý: dùng double để tính, vòng lặp while.
    // ---------------------------------------------------------------
    static int monthsToReachTarget(long principal, double annualRate, long target) {
        // TODO
        return -1;
    }

    // ---------------------------------------------------------------
    // Bài 5: Phí chuyển khoản liên ngân hàng:
    //   - amount < 500,000                -> miễn phí (0)
    //   - 500,000 <= amount <= 10,000,000 -> 2,200
    //   - amount > 10,000,000             -> 0.02% số tiền (amount / 5000),
    //                                        nhưng tối đa 50,000
    // Gợi ý: Math.min
    // ---------------------------------------------------------------
    static long transferFee(long amount) {
        // TODO
        return -1;
    }

    // ================= KHÔNG SỬA PHẦN DƯỚI =================
    static int passed = 0, total = 0;

    static void check(String name, Object actual, Object expected) {
        total++;
        boolean ok = expected.equals(actual);
        if (ok) passed++;
        System.out.println((ok ? "  PASS " : "  FAIL ") + name
                + (ok ? "" : "  -> nhận: " + actual + " | mong đợi: " + expected));
    }

    public static void main(String[] args) {
        System.out.println("Bài 1 - formatVnd");
        check("1500000", formatVnd(1_500_000), "1,500,000 VND");
        check("0", formatVnd(0), "0 VND");
        check("1 tỷ", formatVnd(1_000_000_000L), "1,000,000,000 VND");

        System.out.println("Bài 2 - canWithdraw");
        check("đủ tiền", canWithdraw(1_000_000, 500_000, 50_000), true);
        check("vừa đúng số dư tối thiểu", canWithdraw(1_000_000, 950_000, 50_000), true);
        check("thiếu 1 đồng", canWithdraw(1_000_000, 950_001, 50_000), false);
        check("số tiền âm", canWithdraw(1_000_000, -100, 0), false);
        check("số tiền 0", canWithdraw(1_000_000, 0, 0), false);

        System.out.println("Bài 3 - accountTypeName");
        check("SAVINGS", accountTypeName("SAVINGS"), "Tiết kiệm");
        check("checking", accountTypeName("checking"), "Thanh toán");
        check("' Savings '", accountTypeName(" Savings "), "Tiết kiệm");
        check("LOAN", accountTypeName("LOAN"), "Không rõ");
        check("null", accountTypeName(null), "Không rõ");

        System.out.println("Bài 4 - monthsToReachTarget");
        check("100tr -> 110tr @6%", monthsToReachTarget(100_000_000, 0.06, 110_000_000), 20);
        check("50tr -> 100tr @12%", monthsToReachTarget(50_000_000, 0.12, 100_000_000), 70);
        check("đã đạt mục tiêu", monthsToReachTarget(100, 0.06, 100), 0);

        System.out.println("Bài 5 - transferFee");
        check("499,999", transferFee(499_999), 0L);
        check("500,000", transferFee(500_000), 2_200L);
        check("10,000,000", transferFee(10_000_000), 2_200L);
        check("50,000,000", transferFee(50_000_000), 10_000L);
        check("1 tỷ (chạm trần)", transferFee(1_000_000_000L), 50_000L);

        System.out.println("\nKết quả: " + passed + "/" + total + " PASS"
                + (passed == total ? "  🎉 Hoàn thành bài 01!" : ""));
    }
}
