package hight_throught_put.write_data.repo;

import hight_throught_put.write_data.entity.Diem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DiemRepository extends JpaRepository<Diem, Long> {
    List<Diem> findAllByMaHoSo(String maHoSo);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("DELETE Diem d WHERE d.maHoSo = :maHoSoId")
    void deleteAllByMaHoSo(@Param("maHoSoId") String maHoSoId);

}
