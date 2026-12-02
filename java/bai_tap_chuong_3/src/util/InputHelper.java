package util;

import java.util.Scanner;

/** Các hàm nhập liệu từ bàn phím, tự nhập lại khi dữ liệu không hợp lệ. */
public final class InputHelper {

    private static final Scanner SCANNER = new Scanner(System.in);

    private InputHelper() {
        // Lớp tiện ích, không cho tạo đối tượng
    }

    public static String readString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = SCANNER.nextLine().trim();
            if (!line.isEmpty()) {
                return line;
            }
            System.out.println("  ! Không được để trống, vui lòng nhập lại.");
        }
    }

    public static int readInt(String prompt, int min, int max) {
        while (true) {
            String line = readString(prompt);
            try {
                int value = Integer.parseInt(line);
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.printf("  ! Vui lòng nhập số trong khoảng %d - %d.%n", min, max);
            } catch (NumberFormatException e) {
                System.out.println("  ! Vui lòng nhập một số nguyên.");
            }
        }
    }

    /** Hiển thị các lựa chọn đánh số 1..n và trả về chuỗi được chọn. */
    public static String readChoice(String prompt, String... options) {
        for (int i = 0; i < options.length; i++) {
            System.out.printf("   %d. %s%n", i + 1, options[i]);
        }
        return options[readInt(prompt, 1, options.length) - 1];
    }

    public static boolean confirm(String prompt) {
        while (true) {
            String answer = readString(prompt + " (y/n): ").toLowerCase();
            if (answer.equals("y")) {
                return true;
            }
            if (answer.equals("n")) {
                return false;
            }
            System.out.println("  ! Chỉ nhập y hoặc n.");
        }
    }

    /** Có dòng nhập tiếp theo không (false khi hết dữ liệu, ví dụ Ctrl+D). */
    public static boolean hasMoreInput() {
        return SCANNER.hasNextLine();
    }
}
