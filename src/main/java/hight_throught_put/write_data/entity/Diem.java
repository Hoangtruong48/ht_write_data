package hight_throught_put.write_data.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "diem")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Diem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ma_ho_so", length = 50, nullable = false)
    private String maHoSo;

    @Column(name = "ma_mon_thi", length = 50, nullable = false)
    private String maMonThi;

    @Column(name = "so_diem", nullable = false)
    private Double soDiem;
}
