package hight_throught_put.write_data.response;


import hight_throught_put.write_data.HoSoRequest;
import jakarta.persistence.Column;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class HoSoResponse {
    private String maHoSo;

    // --- THÔNG TIN CÁ NHÂN ---
    private String hoTen;
    private LocalDate ngaySinh;
    private String gioiTinh;
    private String cccd;
    private LocalDate ngayCapCccd;
    private String noiCapCccd;
    private String danToc;
    private String tonGiao;
    private String quocTich;
    private String noiSinh;

    // --- THÔNG TIN LIÊN HỆ ---
    private String email;
    private String soDienThoai;
    private String diaChiThuongTru;
    private String diaChiLienHe;
    private String tinhThanhPho;
    private String quanHuyen;
    private String phuongXa;
    private String hoTenPhuHuynh;
    private String sdtPhuHuynh;

    // --- THÔNG TIN HỌC VẤN ---
    private String maTruongThptLop10;
    private String tenTruongThptLop10;
    private String maTruongThptLop11;
    private String tenTruongThptLop11;
    private String maTruongThptLop12;
    private String tenTruongThptLop12;
    private Integer namTotNghiep;
    private String hanhKiemLop12;
    private String xepLoaiHocLuc;

    // --- THÔNG TIN ƯU TIÊN & HỆ THỐNG ---
    private String khuVucUuTien;
    private String doiTuongUuTien;
    private String trangThaiHoSo;
    private String nguoiTao;
    private LocalDateTime ngayTao;
    private LocalDateTime ngayCapNhat;

    // diem thi & nguyen vong
    private List<HoSoRequest.DiemThi> diemThis;
    private List<HoSoRequest.NguyenVongHs> nguyenVongs;

}
