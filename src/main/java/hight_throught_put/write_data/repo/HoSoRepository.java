package hight_throught_put.write_data.repo;

import hight_throught_put.write_data.entity.HoSo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HoSoRepository extends JpaRepository<HoSo, String> {
}
