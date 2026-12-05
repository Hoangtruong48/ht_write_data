package hight_throught_put.write_data.job;

import hight_throught_put.write_data.entity.OutBoxEvent;
import hight_throught_put.write_data.enums.OutboxStatus;
import hight_throught_put.write_data.repo.OutboxEventRepository;
import hight_throught_put.write_data.service.KafkaProducerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class JobSendKafkaFromOutBoxEvent {
    KafkaProducerService kafkaProducerService;
    OutboxEventRepository outboxEventRepository;
    Logger log = LoggerFactory.getLogger(this.getClass());

    @Scheduled(fixedDelay = 1000)
    public void publishOutBoxEvents() {
        List<OutBoxEvent> pendingEvents = outboxEventRepository
                .findTop5000ByStatusOrderByCreatedAtAsc(OutboxStatus.PENDING);
        if (pendingEvents.isEmpty()) return;

        log.info("Sending {} events to kafka", pendingEvents.size());

        Set<Long> idAll = pendingEvents.stream().map(OutBoxEvent::getId).collect(Collectors.toSet());

        List<Long> idSuccess = kafkaProducerService.publishBatchMessage(pendingEvents);

        idSuccess.forEach(idAll::remove);

        if (!idSuccess.isEmpty()) {
            outboxEventRepository.updateStatusById(idSuccess.stream().toList(), OutboxStatus.SENT);
        }
    }
}
