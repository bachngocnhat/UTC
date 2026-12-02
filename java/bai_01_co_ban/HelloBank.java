// Chạy: java HelloBank.java
public class HelloBank {

    public static void main(String[] args) {
        // ===== 1. Biến và kiểu dữ liệu =====
        String ownerName = "Nguyen Van A";
        final String bankCode = "VCB";          // final ~ const
        long balance = 25_000_000L;             // số tiền VND -> long
        double annualRate = 0.06;               // lãi suất 6%/năm
        boolean active = true;
        var accountNumber = "0123456789";       // var: Java tự suy ra kiểu String

        System.out.println("=== THÔNG TIN TÀI KHOẢN ===");
        System.out.println("Chủ TK : " + ownerName);
        System.out.println("Ngân hàng: " + bankCode + " - STK: " + accountNumber);
        System.out.println(String.format("Số dư  : %,d VND", balance));

        // ===== 2. Bẫy chia số nguyên =====
        System.out.println("\n=== BẪY SỐ HỌC ===");
        System.out.println("7 / 2       = " + (7 / 2));        // 3
        System.out.println("7 / 2.0     = " + (7 / 2.0));      // 3.5
        System.out.println("0.1 + 0.2   = " + (0.1 + 0.2));    // 0.30000000000000004

        // ===== 3. So sánh String =====
        String input = new String("VCB");
        System.out.println("\n=== SO SÁNH STRING ===");
        System.out.println("input == bankCode      : " + (input == bankCode));      // false
        System.out.println("input.equals(bankCode) : " + input.equals(bankCode));   // true

        // ===== 4. if / else =====
        long withdrawAmount = 30_000_000L;
        System.out.println("\n=== RÚT TIỀN " + String.format("%,d", withdrawAmount) + " ===");
        if (!active) {
            System.out.println("Tài khoản đã bị khóa");
        } else if (balance >= withdrawAmount) {
            balance -= withdrawAmount;
            System.out.println("Rút thành công");
        } else {
            System.out.println("Không đủ số dư");
        }

        // ===== 5. switch expression =====
        String accountType = "SAVINGS";
        String typeName = switch (accountType) {
            case "SAVINGS" -> "Tiết kiệm";
            case "CHECKING" -> "Thanh toán";
            default -> "Không rõ";
        };
        System.out.println("Loại TK: " + typeName);

        // ===== 6. Vòng lặp: lãi kép theo tháng trong 12 tháng =====
        System.out.println("\n=== LÃI KÉP 12 THÁNG (dùng double, chưa chính xác tuyệt đối) ===");
        double money = balance;                 // long -> double: tự động
        double monthlyRate = annualRate / 12;
        for (int month = 1; month <= 12; month++) {
            money = money * (1 + monthlyRate);
            if (month % 3 == 0) {               // in mỗi quý
                System.out.println(String.format("Tháng %2d: %,.0f VND", month, money));
            }
        }

        // ===== 7. for-each qua mảng =====
        String[] banks = {"VCB", "TCB", "MB", "ACB"};
        System.out.print("\nNgân hàng hỗ trợ: ");
        for (String b : banks) {
            System.out.print(b + " ");
        }
        System.out.println();
    }
}
