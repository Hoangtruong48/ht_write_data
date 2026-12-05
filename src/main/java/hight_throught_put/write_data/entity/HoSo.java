package hight_throught_put.write_data.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "ho_so")
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
public class HoSo {

    @Id
    @Column(name = "ma_ho_so", length = 50, nullable = false)
    @GeneratedValue(strategy = GenerationType.UUID)
    private String maHoSo;

    // --- THÔNG TIN CÁ NHÂN ---
    @Column(name = "ho_ten", length = 100, nullable = false)
    private String hoTen;
    @Column(name = "ngay_sinh")
    private LocalDate ngaySinh;
    @Column(name = "gioi_tinh", length = 10)
    private String gioiTinh;
    @Column(name = "cccd", length = 20, unique = true, nullable = false)
    private String cccd;
    @Column(name = "ngay_cap_cccd")
    private LocalDate ngayCapCccd;
    @Column(name = "noi_cap_cccd", length = 100)
    private String noiCapCccd;
    @Column(name = "dan_toc", length = 50)
    private String danToc;
    @Column(name = "ton_giao", length = 50)
    private String tonGiao;
    @Column(name = "quoc_tich", length = 50)
    private String quocTich;
    @Column(name = "noi_sinh", length = 100)
    private String noiSinh;

    // --- THÔNG TIN LIÊN HỆ ---
    @Column(name = "email", length = 100)
    private String email;
    @Column(name = "so_dien_thoai", length = 15)
    private String soDienThoai;
    @Column(name = "dia_chi_thuong_tru", length = 255)
    private String diaChiThuongTru;
    @Column(name = "dia_chi_lien_he", length = 255)
    private String diaChiLienHe;
    @Column(name = "tinh_thanh_pho", length = 100)
    private String tinhThanhPho;
    @Column(name = "quan_huyen", length = 100)
    private String quanHuyen;
    @Column(name = "phuong_xa", length = 100)
    private String phuongXa;
    @Column(name = "ho_ten_phu_huynh", length = 100)
    private String hoTenPhuHuynh;
    @Column(name = "sdt_phu_huynh", length = 15)
    private String sdtPhuHuynh;

    // --- THÔNG TIN HỌC VẤN ---
    @Column(name = "ma_truong_thpt_lop_10", length = 20)
    private String maTruongThptLop10;
    @Column(name = "ten_truong_thpt_lop_10", length = 150)
    private String tenTruongThptLop10;
    @Column(name = "ma_truong_thpt_lop_11", length = 20)
    private String maTruongThptLop11;
    @Column(name = "ten_truong_thpt_lop_11", length = 150)
    private String tenTruongThptLop11;
    @Column(name = "ma_truong_thpt_lop_12", length = 20)
    private String maTruongThptLop12;
    @Column(name = "ten_truong_thpt_lop_12", length = 150)
    private String tenTruongThptLop12;
    @Column(name = "nam_tot_nghiep")
    private Integer namTotNghiep;
    @Column(name = "hanh_kiem_lop_12", length = 20)
    private String hanhKiemLop12;
    @Column(name = "xep_loai_hoc_luc", length = 20)
    private String xepLoaiHocLuc;

    // --- THÔNG TIN ƯU TIÊN & HỆ THỐNG ---
    @Column(name = "khu_vuc_uu_tien", length = 10)
    private String khuVucUuTien;
    @Column(name = "doi_tuong_uu_tien", length = 10)
    private String doiTuongUuTien;
    @Column(name = "trang_thai_ho_so", length = 30)
    private String trangThaiHoSo;
    @Column(name = "nguoi_tao", length = 50)
    private String nguoiTao;
    @Column(name = "ngay_tao")
    private LocalDateTime ngayTao;
    @Column(name = "ngay_cap_nhat")
    private LocalDateTime ngayCapNhat;
}
