package hight_throught_put.write_data.entity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "nguyen_vong")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NguyenVong {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ma_ho_so", length = 50, nullable = false)
    private String maHoSo;

    @Column(name = "thu_tu_dang_ky", nullable = false)
    private Integer thuTuDangKy;

    @Column(name = "ma_truong", length = 50, nullable = false)
    private String maTruong;

    @Column(name = "diem_uu_tien")
    private Double diemUuTien;
}
