package com.sportsbooking.view.common;

import java.awt.Component;
import java.awt.Cursor;                          // Con trỏ chuột (mũi tên, đồng hồ chờ...)
import java.util.concurrent.ExecutionException;  // Lỗi bọc ngoài khi việc chạy nền bị lỗi
import java.util.function.Consumer;              // Kiểu "hàm nhận 1 tham số, không trả về gì"
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.swing.SwingWorker;                  // Công cụ chạy việc nền của Swing

import com.sportsbooking.service.ServiceException;

/*
 * ============================================================================
 * BackgroundTask: CHẠY VIỆC TỐN THỜI GIAN Ở LUỒNG NỀN (file quan trọng, đọc chậm)
 * ============================================================================
 * VẤN ĐỀ:
 *   Swing chỉ có MỘT luồng giao diện (EDT) lo vẽ màn hình và nhận cú bấm chuột.
 *   Nếu truy vấn CSDL ngay trên EDT (mất 0,5 giây chẳng hạn) thì trong lúc đó
 *   cửa sổ bị ĐƠ: không bấm được, không vẽ lại được.
 *
 * CÁCH GIẢI: SwingWorker
 *   - doInBackground(): chạy ở LUỒNG NỀN → truy vấn CSDL thoải mái, KHÔNG được đụng vào component.
 *   - done()          : Swing tự gọi trên EDT khi việc nền xong → được phép cập nhật giao diện.
 *   Giống trong React Native:  const user = await api.login(...); setState(user);
 *
 * Lớp này gói SwingWorker lại cho gọn, để mọi màn hình chỉ cần viết:
 *     BackgroundTask.run(this,
 *             () -> authService.login(u, p),       // việc chạy nền
 *             user -> openMainFrame(user));         // việc làm trên EDT khi thành công
 * Có ServiceException thì tự hiện thông báo lỗi tiếng Việt.
 *
 * Ai gọi file này?  LoginFrame, MainFrame, ChangePasswordDialog, và mọi màn hình sau này.
 * Luồng đăng nhập: BƯỚC 4 (chuyển sang luồng nền) và BƯỚC 10 (quay về EDT).
 * ============================================================================
 */
public final class BackgroundTask {

    private static final Logger LOG = Logger.getLogger(BackgroundTask.class.getName());

    /*
     * Work<T>: "một việc trả về kết quả kiểu T, được phép ném ServiceException".
     * @FunctionalInterface: interface chỉ có MỘT hàm → viết bằng lambda được, ví dụ () -> authService.login(u, p)
     * <T> là GENERIC (kiểu tổng quát): T có thể là User, String, List<...>... tùy lúc dùng.
     * Java có sẵn Callable nhưng Callable ném Exception chung chung; tự định nghĩa để chỉ ném ServiceException.
     */
    @FunctionalInterface
    public interface Work<T> {
        T call() throws ServiceException;
    }

    private BackgroundTask() {   // Chỉ có hàm static
    }

    /**
     * Bản ngắn: lỗi thì tự hiện hộp thoại báo lỗi.
     * <T> trước kiểu trả về: hàm generic, T được Java tự suy ra từ lambda truyền vào.
     */
    public static <T> void run(Component owner, Work<T> work, Consumer<T> onSuccess) {
        // Gọi bản đầy đủ bên dưới, với onError = hiện hộp thoại lỗi
        run(owner, work, onSuccess, error -> Dialogs.showError(owner, error));
    }

    /**
     * Bản đầy đủ: tự quyết định cách báo lỗi (ví dụ LoginFrame hiện chữ đỏ dưới form).
     *
     * @param owner     cửa sổ đang chờ, để đổi con trỏ chuột thành đồng hồ (có thể null)
     * @param work      việc chạy ở LUỒNG NỀN (gọi service)
     * @param onSuccess việc làm trên EDT khi thành công, nhận kết quả của work
     * @param onError   việc làm trên EDT khi lỗi, nhận câu báo lỗi tiếng Việt
     */
    public static <T> void run(Component owner, Work<T> work, Consumer<T> onSuccess, Consumer<String> onError) {
        if (owner != null) {
            owner.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));   // Con trỏ chuột: đang chờ
        }

        // Tạo một SwingWorker "vô danh" (anonymous class): vừa kế thừa vừa viết luôn nội dung.
        // SwingWorker<T, Void>: T = kiểu kết quả, Void = không dùng tính năng báo tiến độ.
        new SwingWorker<T, Void>() {

            // [BƯỚC 4] Chạy ở LUỒNG NỀN. KHÔNG được đụng vào JLabel, JButton... ở đây.
            @Override
            protected T doInBackground() throws Exception {
                return work.call();   // Gọi lambda đã truyền vào, ví dụ authService.login(...)
            }

            // [BƯỚC 10] Swing tự gọi hàm này trên EDT khi doInBackground() xong (dù thành công hay lỗi)
            @Override
            protected void done() {
                if (owner != null) {
                    owner.setCursor(Cursor.getDefaultCursor());   // Trả lại con trỏ chuột bình thường
                }
                try {
                    // get() lấy kết quả của doInBackground().
                    // Nếu doInBackground() đã ném lỗi, get() ném ExecutionException bọc lỗi đó bên trong.
                    onSuccess.accept(get());   // Thành công → gọi lambda onSuccess với kết quả
                } catch (ExecutionException e) {
                    Throwable cause = e.getCause();   // Lấy lỗi thật nằm bên trong
                    if (cause instanceof ServiceException) {
                        // Lỗi nghiệp vụ, đã có câu tiếng Việt → đưa cho onError hiện lên
                        onError.accept(cause.getMessage());
                    } else {
                        // Lỗi ngoài dự kiến (lỗi lập trình) → ghi log chi tiết, báo câu chung chung
                        LOG.log(Level.SEVERE, "Lỗi không mong muốn", cause);
                        onError.accept("Đã xảy ra lỗi không mong muốn. Vui lòng thử lại.");
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();   // Luồng bị ngắt: giữ lại cờ "bị ngắt" theo quy ước Java
                }
            }
        }.execute();   // Bắt đầu chạy. Hàm run() kết thúc NGAY, không chờ việc nền xong.
    }
}
