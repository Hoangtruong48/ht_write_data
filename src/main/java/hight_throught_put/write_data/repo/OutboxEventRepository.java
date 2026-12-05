package hight_throught_put.write_data.repo;

import hight_throught_put.write_data.entity.OutBoxEvent;
import hight_throught_put.write_data.enums.OutboxStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface OutboxEventRepository extends JpaRepository<OutBoxEvent, Long> {
    List<OutBoxEvent> findTop5000ByStatusOrderByCreatedAtAsc(OutboxStatus outboxStatus);

    @Transactional
    @Modifying
    @Query("UPDATE OutBoxEvent e SET e.status = :status WHERE e.id IN :ids")
    void updateStatusById(@Param("ids") List<Long> id, @Param("status") OutboxStatus status);
}
