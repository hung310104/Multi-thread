package com.example.threading;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class MainActivity extends AppCompatActivity {

    // Khai báo các biến giao diện
    private TextView tvResult;
    private Button btnFetch;

    // Khai báo ExecutorService và Handler
    private ExecutorService executorService;
    private Handler mainHandler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main); // Đảm bảo tên file XML khớp

        // Ánh xạ View
        tvResult = findViewById(R.id.tvResult);
        btnFetch = findViewById(R.id.btnFetch);

        // Khởi tạo Executor với 2 luồng
        executorService = Executors.newFixedThreadPool(2);
        // Handler gắn với Main Thread để cập nhật UI
        mainHandler = new Handler(Looper.getMainLooper());

        // Bắt sự kiện click nút
        btnFetch.setOnClickListener(v -> startFetchingData());
    }

    private void startFetchingData() {
        // Cập nhật UI ngay lập tức
        tvResult.setText("Đang tải dữ liệu (chờ 3 giây)...");
        btnFetch.setEnabled(false); // Khóa nút để người dùng không bấm nhiều lần

        // Dùng một luồng nền để quản lý tiến trình Callable và lấy Future
        executorService.execute(() -> {

            // 1. Định nghĩa công việc
            Callable<String> fetchTask = () -> {
                Thread.sleep(3000); // Giả lập mạng bị chậm 3 giây
                return "Dữ liệu tải thành công từ Server!";
            };

            // 2. Giao việc và nhận Future
            Future<String> future = executorService.submit(fetchTask);

            try {
                // 3. Lệnh này sẽ đứng chờ 3 giây cho đến khi fetchTask xong
                String result = future.get();

                // 4. Có kết quả rồi, gửi về UI Thread
                mainHandler.post(() -> {
                    tvResult.setText(result);
                    btnFetch.setEnabled(true); // Mở khóa nút lại
                });

            } catch (Exception e) {
                // Bắt lỗi nếu có
                mainHandler.post(() -> {
                    tvResult.setText("Đã xảy ra lỗi: " + e.getMessage());
                    btnFetch.setEnabled(true);
                });
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Dọn dẹp RAM khi thoát ứng dụng
        if (executorService != null && !executorService.isShutdown()) {
            executorService.shutdownNow();
        }
    }
}
