package hight_throught_put.write_data.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import com.qlsc.qlsc_common.constant.KafkaConstant;
@Configuration
public class KafkaTopicConfig {

    @Bean
    public NewTopic bookingTopic() {
        return TopicBuilder.name(KafkaConstant.TOPIC_SYNC_DATA)
                .partitions(1)
                .replicas(1)
                .build();
    }

}

