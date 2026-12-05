package hight_throught_put.write_data.entity;

import hight_throught_put.write_data.enums.OutboxStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "outbox_event")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OutBoxEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String aggregateId; // (dùng làm Kafka Key)
    private String topic;       // Tên topic Kafka cần gửi tới

    @Column(columnDefinition = "TEXT")
    private String payload;     // Chuỗi JSON của SyncHoSoMessage

    @Enumerated(EnumType.STRING)
    private OutboxStatus status; // PENDING, SENT, FAILED

    private LocalDateTime createdAt;
}
