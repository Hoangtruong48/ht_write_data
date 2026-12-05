package hight_throught_put.write_data.repo;

import hight_throught_put.write_data.entity.NguyenVong;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NguyenVongRepository extends JpaRepository<NguyenVong, Long> {
    List<NguyenVong> findAllByMaHoSoOrderByThuTuDangKyAsc(String maHoSo);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("DELETE FROM NguyenVong nv WHERE nv.maHoSo = :maHoSoId")
    void deleteAllByMaHoSo(@Param("maHoSoId")String maHoSoId);

}
