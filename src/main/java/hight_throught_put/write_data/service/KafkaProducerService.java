package hight_throught_put.write_data.service;

import hight_throught_put.write_data.entity.OutBoxEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class KafkaProducerService {
    KafkaTemplate<String, String> kafkaTemplate;
    Logger log = LoggerFactory.getLogger(this.getClass());

    public List<Long> publishBatchMessage(List<OutBoxEvent> events) {
        CopyOnWriteArrayList<Long> idSuccess = new CopyOnWriteArrayList<>();
        List<CompletableFuture<Object>> futures = events.stream()
                .map(ev -> kafkaTemplate.send(ev.getTopic(), ev.getPayload())
                        .handle((result, ex) -> {
                                    if (ex == null) {
                                        idSuccess.add(ev.getId());
                                    } else {
                                        log.error("Error sending message id : {}", ev.getId(), ex);
                                    }
                                    return null;
                        }
                        ))
                .toList();
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        return idSuccess;

    }
}
