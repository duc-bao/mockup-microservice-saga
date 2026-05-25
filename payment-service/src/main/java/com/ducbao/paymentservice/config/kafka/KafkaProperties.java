package com.ducbao.paymentservice.config.kafka;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Map;

@ConfigurationProperties(prefix = "app.kafka")
@Configuration
@Data
public class KafkaProperties {
    private Map<String, TopicDetails> topics;

    @Data
    public static class TopicDetails {
        private String name;
        private Integer partitions;
        private Integer replicas;
    }
}
