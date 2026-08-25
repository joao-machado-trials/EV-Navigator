package com.chargehub.station.kafka;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    @Bean
    public NewTopic stationEventsTopic() {
        return TopicBuilder.name("station-events")
                .partitions(3)
                .replicas(3)
                .build();
    }
}
