package hight_throught_put.write_data.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.qlsc.qlsc_common.enums.SyncDataType;
import hight_throught_put.write_data.HoSoRequest;
import hight_throught_put.write_data.entity.Diem;
import hight_throught_put.write_data.entity.HoSo;
import hight_throught_put.write_data.entity.NguyenVong;
import hight_throught_put.write_data.repo.DiemRepository;
import hight_throught_put.write_data.repo.HoSoRepository;
import hight_throught_put.write_data.repo.HoSoSyncDataRepository;
import hight_throught_put.write_data.repo.NguyenVongRepository;
import hight_throught_put.write_data.response.HoSoResponse;
import hight_throught_put.write_data.service.i1.IWriteHosoService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicLong;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class WriteHoSoServiceImpl implements IWriteHosoService {
    Logger log = LoggerFactory.getLogger(this.getClass());
    HoSoRepository hoSoRepository;
    NguyenVongRepository nguyenVongRepository;
    DiemRepository diemRepository;
    HoSoSyncDataRepository hoSoSyncDataRepository;

    static final AtomicLong CCCD_COUNTER = new AtomicLong(System.currentTimeMillis());

    @Override
    @Transactional(readOnly = true)
    public HoSoResponse getHoSoById(String maHoSoId) {
        HoSo hoSo = hoSoRepository.findById(maHoSoId).orElse(null);
        if (hoSo == null) throw new RuntimeException("Ho so not found");
        List<NguyenVong> nguyenVongs = nguyenVongRepository.findAllByMaHoSoOrderByThuTuDangKyAsc(maHoSoId);
        List<Diem> diems = diemRepository.findAllByMaHoSo(maHoSoId);
        return mapToHoSoResponse(hoSo, nguyenVongs, diems);
    }

    @Override
    public HoSoResponse createHoSo(HoSoRequest hoSoRequest) throws JsonProcessingException {
        HoSoResponse response = new HoSoResponse();
        HoSo hoSo = new HoSo();
        BeanUtils.copyProperties(hoSoRequest, hoSo);

        hoSoSyncDataRepository.upsertHoSoAndPublishKafka(hoSo, hoSoRequest, SyncDataType.CREATE);

        BeanUtils.copyProperties(hoSoRequest, response);
        response.setMaHoSo(hoSo.getMaHoSo());


        return response;


    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public HoSoResponse updateHoSo(String maHoSoId, HoSoRequest hoSoRequest) throws JsonProcessingException {
        HoSoResponse response = new HoSoResponse();
        HoSo hoSo = hoSoRepository.findById(maHoSoId)
                .orElseThrow(() -> new RuntimeException("Ho so not found"));
        BeanUtils.copyProperties(hoSoRequest, hoSo);
        hoSoSyncDataRepository.upsertHoSoAndPublishKafka(hoSo, hoSoRequest, SyncDataType.UPDATE);

        BeanUtils.copyProperties(hoSoRequest, response);

        return response;
    }

    @Override
    public void deleteHoSo(String maHoSoId) throws JsonProcessingException {
        HoSo hoSo = hoSoRepository.findById(maHoSoId)
                .orElseThrow(() -> new RuntimeException("Ho so not found"));

        hoSoSyncDataRepository.deleteHoSoAndSendKafka(maHoSoId);

    }

    private HoSoResponse mapToHoSoResponse(HoSo hoSo, List<NguyenVong> nguyenVongs, List<Diem> diems) {
        HoSoResponse response = new HoSoResponse();

        // 1. Map thông tin từ bảng HoSo (Copy chay bằng Setter để đạt Performance tốt nhất)
        response.setMaHoSo(hoSo.getMaHoSo());
        response.setHoTen(hoSo.getHoTen());
        response.setNgaySinh(hoSo.getNgaySinh());
        response.setGioiTinh(hoSo.getGioiTinh());
        response.setCccd(hoSo.getCccd());
        response.setNgayCapCccd(hoSo.getNgayCapCccd());
        response.setNoiCapCccd(hoSo.getNoiCapCccd());
        response.setDanToc(hoSo.getDanToc());
        response.setTonGiao(hoSo.getTonGiao());
        response.setQuocTich(hoSo.getQuocTich());
        response.setNoiSinh(hoSo.getNoiSinh());

        response.setEmail(hoSo.getEmail());
        response.setSoDienThoai(hoSo.getSoDienThoai());
        response.setDiaChiThuongTru(hoSo.getDiaChiThuongTru());
        response.setDiaChiLienHe(hoSo.getDiaChiLienHe());
        response.setTinhThanhPho(hoSo.getTinhThanhPho());
        response.setQuanHuyen(hoSo.getQuanHuyen());
        response.setPhuongXa(hoSo.getPhuongXa());
        response.setHoTenPhuHuynh(hoSo.getHoTenPhuHuynh());
        response.setSdtPhuHuynh(hoSo.getSdtPhuHuynh());

        response.setMaTruongThptLop10(hoSo.getMaTruongThptLop10());
        response.setTenTruongThptLop10(hoSo.getTenTruongThptLop10());
        response.setMaTruongThptLop11(hoSo.getMaTruongThptLop11());
        response.setTenTruongThptLop11(hoSo.getTenTruongThptLop11());
        response.setMaTruongThptLop12(hoSo.getMaTruongThptLop12());
        response.setTenTruongThptLop12(hoSo.getTenTruongThptLop12());
        response.setNamTotNghiep(hoSo.getNamTotNghiep());
        response.setHanhKiemLop12(hoSo.getHanhKiemLop12());
        response.setXepLoaiHocLuc(hoSo.getXepLoaiHocLuc());

        response.setKhuVucUuTien(hoSo.getKhuVucUuTien());
        response.setDoiTuongUuTien(hoSo.getDoiTuongUuTien());
        response.setTrangThaiHoSo(hoSo.getTrangThaiHoSo());
        response.setNguoiTao(hoSo.getNguoiTao());
        response.setNgayTao(hoSo.getNgayTao());
        response.setNgayCapNhat(hoSo.getNgayCapNhat());

        // 2. Map danh sách Điểm dùng Java Stream
        if (diems != null && !diems.isEmpty()) {
            List<HoSoRequest.DiemThi> diemThiList = diems.stream().map(d -> {
                HoSoRequest.DiemThi dto = new HoSoRequest.DiemThi();
                dto.setMaMonThi(d.getMaMonThi());
                dto.setSoDiem(d.getSoDiem());
                return dto;
            }).toList();
            response.setDiemThis(diemThiList);
        }

        // 3. Map danh sách Nguyện Vọng dùng Java Stream
        if (nguyenVongs != null && !nguyenVongs.isEmpty()) {
            List<HoSoRequest.NguyenVongHs> nvList = nguyenVongs.stream().map(nv -> {
                HoSoRequest.NguyenVongHs dto = new HoSoRequest.NguyenVongHs();
                dto.setThuTuDangKy(nv.getThuTuDangKy());
                dto.setMaTruong(nv.getMaTruong());
                dto.setDiemUuTien(nv.getDiemUuTien());
                return dto;
            }).toList();
            response.setNguyenVongs(nvList);
        }

        return response;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createBatchFakeHoSo(int n) throws JsonProcessingException {
        if (n <= 0) return;

        final int BATCH_SIZE = 500;
        List<HoSo> hoSoBatch = new ArrayList<>(BATCH_SIZE);
        List<HoSoRequest> requestBatch = new ArrayList<>(BATCH_SIZE);

        for (int i = 1; i <= n; i++) {
            // Sinh CCCD 12 chữ số duy nhất tuyệt đối (vì cột cccd có unique = true)
            String uniqueCccd = String.format("%012d", CCCD_COUNTER.incrementAndGet() % 1_000_000_000_000L);

            HoSoRequest req = buildFakeHoSoRequest(i, uniqueCccd);
            HoSo hoSo = mapRequestToEntity(req);

            hoSoBatch.add(hoSo);
            requestBatch.add(req);

            // Cứ đủ 500 hồ sơ hoặc đến phần tử cuối cùng thì đẩy xuống DB 1 lần
            if (hoSoBatch.size() == BATCH_SIZE || i == n) {
                hoSoSyncDataRepository.batchInsertHoSoAndOutbox(hoSoBatch, requestBatch);
                hoSoBatch.clear();
                requestBatch.clear();
                log.info("Đã batch insert thành công {}/{} hồ sơ", i, n);
            }
        }
    }

    private HoSoRequest buildFakeHoSoRequest(int index, String uniqueCccd) {
        ThreadLocalRandom rand = ThreadLocalRandom.current();
        LocalDateTime now = LocalDateTime.now();

        HoSoRequest req = new HoSoRequest();
        // --- THÔNG TIN CÁ NHÂN ---
        req.setHoTen("Nguyễn Văn Test " + index);
        req.setNgaySinh(LocalDate.of(2008, rand.nextInt(1, 13), rand.nextInt(1, 29)));
        req.setGioiTinh(index % 2 == 0 ? "Nam" : "Nữ");
        req.setCccd(uniqueCccd);
        req.setNgayCapCccd(LocalDate.of(2023, 5, 10));
        req.setNoiCapCccd("Cục Cảnh sát QLHC về TTXH");
        req.setDanToc("Kinh");
        req.setTonGiao("Không");
        req.setQuocTich("Việt Nam");
        req.setNoiSinh("Hà Nội");

        // --- THÔNG TIN LIÊN HỆ ---
        req.setEmail("thisinh" + index + "@gmail.com");
        req.setSoDienThoai(String.format("09%08d", index % 100_000_000));
        req.setDiaChiThuongTru("Số " + index + " Đường Cầu Giấy, Hà Nội");
        req.setDiaChiLienHe("Số " + index + " Đường Cầu Giấy, Hà Nội");
        req.setTinhThanhPho("Hà Nội");
        req.setQuanHuyen("Cầu Giấy");
        req.setPhuongXa("Dịch Vọng");
        req.setHoTenPhuHuynh("Nguyễn Phụ Huynh " + index);
        req.setSdtPhuHuynh(String.format("098%07d", index % 10_000_000));

        // --- THÔNG TIN HỌC VẤN ---
        req.setMaTruongThptLop10("THPT_CG");
        req.setTenTruongThptLop10("THPT Cầu Giấy");
        req.setMaTruongThptLop11("THPT_CG");
        req.setTenTruongThptLop11("THPT Cầu Giấy");
        req.setMaTruongThptLop12("THPT_CG");
        req.setTenTruongThptLop12("THPT Cầu Giấy");
        req.setNamTotNghiep(2026);
        req.setHanhKiemLop12("Tốt");
        req.setXepLoaiHocLuc("Giỏi");

        // --- THÔNG TIN ƯU TIÊN & HỆ THỐNG ---
        req.setKhuVucUuTien("KV3");
        req.setDoiTuongUuTien("00");
        req.setTrangThaiHoSo("MOI_TAO");
        req.setNguoiTao("SYSTEM_BATCH");
        req.setNgayTao(now);
        req.setNgayCapNhat(now);

        // --- FAKE ĐIỂM THI (3 môn) ---
        HoSoRequest.DiemThi toan = new HoSoRequest.DiemThi();
        toan.setMaMonThi("TOAN");
        toan.setSoDiem(Math.round(rand.nextDouble(5.0, 10.0) * 100.0) / 100.0);

        HoSoRequest.DiemThi ly = new HoSoRequest.DiemThi();
        ly.setMaMonThi("LY");
        ly.setSoDiem(Math.round(rand.nextDouble(5.0, 10.0) * 100.0) / 100.0);

        HoSoRequest.DiemThi hoa = new HoSoRequest.DiemThi();
        hoa.setMaMonThi("HOA");
        hoa.setSoDiem(Math.round(rand.nextDouble(5.0, 10.0) * 100.0) / 100.0);

        req.setDiemThis(List.of(toan, ly, hoa));

        // --- FAKE NGUYỆN VỌNG (2 nguyện vọng) ---
        HoSoRequest.NguyenVongHs nv1 = new HoSoRequest.NguyenVongHs();
        nv1.setThuTuDangKy(1);
        nv1.setMaTruong("BKA");
        nv1.setDiemUuTien(0.25);

        HoSoRequest.NguyenVongHs nv2 = new HoSoRequest.NguyenVongHs();
        nv2.setThuTuDangKy(2);
        nv2.setMaTruong("UET");
        nv2.setDiemUuTien(0.0);

        req.setNguyenVongs(List.of(nv1, nv2));

        return req;
    }

    private HoSo mapRequestToEntity(HoSoRequest req) {
        return HoSo.builder()
                .hoTen(req.getHoTen())
                .ngaySinh(req.getNgaySinh())
                .gioiTinh(req.getGioiTinh())
                .cccd(req.getCccd())
                .ngayCapCccd(req.getNgayCapCccd())
                .noiCapCccd(req.getNoiCapCccd())
                .danToc(req.getDanToc())
                .tonGiao(req.getTonGiao())
                .quocTich(req.getQuocTich())
                .noiSinh(req.getNoiSinh())
                .email(req.getEmail())
                .soDienThoai(req.getSoDienThoai())
                .diaChiThuongTru(req.getDiaChiThuongTru())
                .diaChiLienHe(req.getDiaChiLienHe())
                .tinhThanhPho(req.getTinhThanhPho())
                .quanHuyen(req.getQuanHuyen())
                .phuongXa(req.getPhuongXa())
                .hoTenPhuHuynh(req.getHoTenPhuHuynh())
                .sdtPhuHuynh(req.getSdtPhuHuynh())
                .maTruongThptLop10(req.getMaTruongThptLop10())
                .tenTruongThptLop10(req.getTenTruongThptLop10())
                .maTruongThptLop11(req.getMaTruongThptLop11())
                .tenTruongThptLop11(req.getTenTruongThptLop11())
                .maTruongThptLop12(req.getMaTruongThptLop12())
                .tenTruongThptLop12(req.getTenTruongThptLop12())
                .namTotNghiep(req.getNamTotNghiep())
                .hanhKiemLop12(req.getHanhKiemLop12())
                .xepLoaiHocLuc(req.getXepLoaiHocLuc())
                .khuVucUuTien(req.getKhuVucUuTien())
                .doiTuongUuTien(req.getDoiTuongUuTien())
                .trangThaiHoSo(req.getTrangThaiHoSo())
                .nguoiTao(req.getNguoiTao())
                .ngayTao(req.getNgayTao())
                .ngayCapNhat(req.getNgayCapNhat())
                .build();
    }
}
