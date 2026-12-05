package hight_throught_put.write_data.service;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.util.StopWatch;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class DataGenerateService {

    JdbcTemplate jdbcTemplate;
    TransactionTemplate transactionTemplate;
    Logger log = LoggerFactory.getLogger(DataGenerateService.class);



    public void generateMillionRecords(int number) {
        int totalRecords = 1_000_000 * number;
        int batchSize = 1500; // Mỗi luồng sẽ xử lý 10.000 hồ sơ mỗi lần
        int totalBatches = totalRecords / batchSize;

        // Mở tối đa 5 luồng theo yêu cầu
        ExecutorService executorService = Executors.newFixedThreadPool(10);
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();

        log.info("Bắt đầu generate và insert 1,000,000 hồ sơ với 5 luồng...");

        for (int i = 0; i < totalBatches; i++) {
            final int batchIndex = i;
            executorService.submit(() -> {
                int startId = batchIndex * batchSize + 1;
                int currentBatchSize = Math.min(batchSize, totalRecords - startId + 1);

                // BẮT BUỘC: Gom cả 3 bảng vào 1 Transaction duy nhất
                transactionTemplate.executeWithoutResult(status -> {
                    processBatch(startId, currentBatchSize);
                });
            });
        }

        // Đóng executor và chờ các luồng hoàn thành
        executorService.shutdown();
        try {
            boolean k = executorService.awaitTermination(1, TimeUnit.HOURS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        stopWatch.stop();
        log.info("Đã insert xong 5,000,000 hồ sơ. Tổng thời gian: {} giây.", stopWatch.getTotalTimeSeconds());
    }

    private void processBatch(int startId, int size) {
        List<Object[]> hoSoBatch = new ArrayList<>(size);
        List<Object[]> nguyenVongBatch = new ArrayList<>(size * 3);
        List<Object[]> diemBatch = new ArrayList<>(size * 3);

        LocalDate ngaySinh = LocalDate.of(2005, 1, 1);
        LocalDate ngayCapCccd = LocalDate.of(2021, 5, 10);
        LocalDateTime now = LocalDateTime.now();

        for (int i = 0; i < size; i++) {
            int currentIndex = startId + i;
            String maHoSo = "HS" + String.format("%07d", currentIndex);
            String cccd = String.format("%012d", currentIndex); // Đảm bảo Unique CCCD

            // 1. Data Hồ Sơ (35 parameters)
            hoSoBatch.add(new Object[]{
                    maHoSo, "Nguyen Van " + currentIndex, ngaySinh, "Nam", cccd, ngayCapCccd,
                    "Cục CS QLHC về TTXH", "Kinh", "Không", "Việt Nam", "Hà Nội",
                    "email" + currentIndex + "@gmail.com", "09" + String.format("%08d", currentIndex),
                    "Hà Nội", "Hà Nội", "Hà Nội", "Cầu Giấy", "Dịch Vọng",
                    "Phu Huynh " + currentIndex, "098" + String.format("%07d", currentIndex),
                    "THPT01", "THPT Cầu Giấy", "THPT01", "THPT Cầu Giấy", "THPT01", "THPT Cầu Giấy",
                    2023, "Tốt", "Giỏi", "KV3", "01", "SUBMITTED", "System", now, now
            });

            // 2. Data Nguyện Vọng (Random từ 1 đến 3)
            int soNguyenVong = ThreadLocalRandom.current().nextInt(1, 4); // Random 1, 2 hoặc 3
            for (int nv = 1; nv <= soNguyenVong; nv++) {
                nguyenVongBatch.add(new Object[]{
                        maHoSo, nv, "TRUONG_" + ThreadLocalRandom.current().nextInt(1, 100), 0.0
                });
            }

            // 3. Data Điểm (Luôn luôn 3 môn: TOAN, VAN, ANH)
            diemBatch.add(new Object[]{ maHoSo, "TOAN", roundDiem(ThreadLocalRandom.current().nextDouble(5.0, 10.0)) });
            diemBatch.add(new Object[]{ maHoSo, "VAN",  roundDiem(ThreadLocalRandom.current().nextDouble(5.0, 10.0)) });
            diemBatch.add(new Object[]{ maHoSo, "ANH",  roundDiem(ThreadLocalRandom.current().nextDouble(5.0, 10.0)) });
        }

        // Insert vào DB bằng JdbcTemplate.batchUpdate
        insertHoSo(hoSoBatch);
        insertNguyenVong(nguyenVongBatch);
        insertDiem(diemBatch);
    }

    private double roundDiem(double diem) {
        return Math.round(diem * 100.0) / 100.0;
    }

    private void insertHoSo(List<Object[]> batch) {
        String sql = """
            INSERT INTO ho_so (
                ma_ho_so, ho_ten, ngay_sinh, gioi_tinh, cccd, ngay_cap_cccd, noi_cap_cccd, dan_toc, ton_giao, 
                quoc_tich, noi_sinh, email, so_dien_thoai, dia_chi_thuong_tru, dia_chi_lien_he, tinh_thanh_pho, 
                quan_huyen, phuong_xa, ho_ten_phu_huynh, sdt_phu_huynh, ma_truong_thpt_lop_10, ten_truong_thpt_lop_10, 
                ma_truong_thpt_lop_11, ten_truong_thpt_lop_11, ma_truong_thpt_lop_12, ten_truong_thpt_lop_12, 
                nam_tot_nghiep, hanh_kiem_lop_12, xep_loai_hoc_luc, khu_vuc_uu_tien, doi_tuong_uu_tien, 
                trang_thai_ho_so, nguoi_tao, ngay_tao, ngay_cap_nhat
            ) VALUES (
                ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?
            )
        """;
        jdbcTemplate.batchUpdate(sql, batch);
    }

    private void insertNguyenVong(List<Object[]> batch) {
        String sql = "INSERT INTO nguyen_vong (ma_ho_so, thu_tu_dang_ky, ma_truong, diem_uu_tien) VALUES (?, ?, ?, ?)";
        jdbcTemplate.batchUpdate(sql, batch);
    }

    private void insertDiem(List<Object[]> batch) {
        String sql = "INSERT INTO diem (ma_ho_so, ma_mon_thi, so_diem) VALUES (?, ?, ?)";
        jdbcTemplate.batchUpdate(sql, batch);
    }
}
