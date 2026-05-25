package com.ducbao.paymentservice.config.kafka;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.*;
import org.springframework.kafka.listener.ContainerProperties;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.support.serializer.ErrorHandlingDeserializer;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.kafka.support.serializer.JsonSerializer;
import org.springframework.util.backoff.FixedBackOff;

import java.util.HashMap;
import java.util.Map;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class KafkaConfiguration {
    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;
    @Value("${spring.kafka.consumer.group-id}")
    private String consumerGroupId;

    @Value("${app.kafka.producer.delivery-timeout-ms}")
    private int deliveryTimeoutMs;

    @Value("${app.kafka.producer.request-timeout-ms}")
    private int requestTimeoutMs;

    @Value("${app.kafka.consumer.single.concurrency}")
    private int singleConcurrency;

    @Value("${app.kafka.consumer.batch.concurrency}")
    private int batchConcurrency;

    @Value("${app.kafka.consumer.batch.max-poll-records}")
    private int maxPollRecords;

    private final KafkaProperties kafkaProperties;

    @Bean
    public ProducerFactory<String, Object> producerFactory() {
        Map<String, Object> props = new HashMap<>();
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);

        props.put(ProducerConfig.ACKS_CONFIG, "all");
        props.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, "true");

        props.put(ProducerConfig.RETRIES_CONFIG, Integer.MAX_VALUE);
        props.put(ProducerConfig.DELIVERY_TIMEOUT_MS_CONFIG, deliveryTimeoutMs);
        props.put(ProducerConfig.REQUEST_TIMEOUT_MS_CONFIG, requestTimeoutMs);
        props.put(ProducerConfig.LINGER_MS_CONFIG, requestTimeoutMs);

        return new DefaultKafkaProducerFactory<>(props);
    }


    @Bean
    public KafkaAdmin.NewTopics kafkaAdminCustom() {
        if (kafkaProperties.getTopics() == null || kafkaProperties.getTopics().isEmpty()) {
            return new KafkaAdmin.NewTopics();
        }

        NewTopic[] newTopics = kafkaProperties.getTopics().values().stream()
                .map(topicDetails -> TopicBuilder.name(topicDetails.getName())
                        .partitions(topicDetails.getPartitions())
                        .replicas(topicDetails.getReplicas()).build())
                .toArray(NewTopic[]::new);
        return new KafkaAdmin.NewTopics(newTopics);
    }

    @Bean
    public KafkaTemplate<String, Object> kafkaTemplate() {
        return new KafkaTemplate<>(producerFactory());
    }

    // ==========================================
    // 2. CÃ¡ÂºÂ¤U HÃƒÅ’NH CONSUMER GÃ¡Â»ÂC (DÃƒâ„¢NG CHUNG)
    // ==========================================
    private Map<String, Object> baseConsumerProps() {
        Map<String, Object> props = new HashMap<>();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ConsumerConfig.GROUP_ID_CONFIG, consumerGroupId);

        // NhÃ¡ÂºÂ¥t quÃƒÂ¡n dÃƒÂ¹ng CÃ¡ÂºÂ¥u hÃƒÂ¬nh qua Map thay vÃƒÂ¬ nhÃ¡Â»â€œi vÃƒÂ o Constructor
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, ErrorHandlingDeserializer.class);
        props.put(ErrorHandlingDeserializer.VALUE_DESERIALIZER_CLASS, JsonDeserializer.class);
        props.put(JsonDeserializer.TRUSTED_PACKAGES, "*");

        props.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, "false");
        return props;
    }

    @Bean("singleStringFactory")
    public ConcurrentKafkaListenerContainerFactory<String, String> singleStringFactory(DefaultErrorHandler errorHandler) {
        Map<String, Object> singleProps = new HashMap<>();
        singleProps.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        singleProps.put(ConsumerConfig.GROUP_ID_CONFIG, consumerGroupId);
        singleProps.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        singleProps.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        singleProps.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, "false");
        singleProps.put(ConsumerConfig.MAX_POLL_RECORDS_CONFIG, 1);

        DefaultKafkaConsumerFactory<String, String> cf = new DefaultKafkaConsumerFactory<>(singleProps);

        ConcurrentKafkaListenerContainerFactory<String, String> factory = new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(cf);
        factory.setConcurrency(singleConcurrency);
        factory.getContainerProperties().setAckMode(ContainerProperties.AckMode.MANUAL_IMMEDIATE);
        factory.setCommonErrorHandler(errorHandler);
        return factory;
    }

    @Bean
    public DefaultErrorHandler errorHandler(KafkaTemplate<String, Object> kafkaTemplate) {
        // Recoverer: Khi mÃ¡Â»Âi retry Ã„â€˜Ã¡Â»Âu thÃ¡ÂºÂ¥t bÃ¡ÂºÂ¡i, Ã„â€˜Ã¡ÂºÂ©y message sang topic cÃƒÂ³ hÃ¡ÂºÂ­u tÃ¡Â»â€˜ ".DLT"
        // VÃƒÂ­ dÃ¡Â»Â¥: topic gÃ¡Â»â€˜c lÃƒÂ  "order-events" -> lÃ¡Â»â€”i sÃ¡ÂºÂ½ vÃƒÂ o "order-events.DLT"
        DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(kafkaTemplate);

        // BackOff: ThÃ¡Â»Â­ lÃ¡ÂºÂ¡i (retry) tÃ¡Â»â€˜i Ã„â€˜a 3 lÃ¡ÂºÂ§n, mÃ¡Â»â€”i lÃ¡ÂºÂ§n cÃƒÂ¡ch nhau 2 giÃƒÂ¢y (2000ms)
        FixedBackOff backOff = new FixedBackOff(2000L, 3L);

        DefaultErrorHandler errorHandler = new DefaultErrorHandler(recoverer, backOff);

        // BÃ¡Â»Â qua retry ngay lÃ¡ÂºÂ­p tÃ¡Â»Â©c vÃ¡Â»â€ºi cÃƒÂ¡c lÃ¡Â»â€”i khÃƒÂ´ng thÃ¡Â»Æ’ cÃ¡Â»Â©u vÃƒÂ£n (VD: LÃ¡Â»â€”i validate dÃ¡Â»Â¯ liÃ¡Â»â€¡u)
        errorHandler.addNotRetryableExceptions(IllegalArgumentException.class);

        return errorHandler;
    }

    // ==========================================
    // 4. FACTORY 1: SINGLE (NHÃ¡ÂºÂ¬N Ã„ÂÃ†Â N LÃ¡ÂºÂº)
    // ==========================================
    @Bean("singleFactory")
    public ConcurrentKafkaListenerContainerFactory<String, Object> singleFactory(DefaultErrorHandler errorHandler) {
        Map<String, Object> singleProps = baseConsumerProps();
        singleProps.put(ConsumerConfig.MAX_POLL_RECORDS_CONFIG, 1);

        DefaultKafkaConsumerFactory<String, Object> cf = new DefaultKafkaConsumerFactory<>(singleProps);

        ConcurrentKafkaListenerContainerFactory<String, Object> factory = new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(cf);
        factory.setConcurrency(singleConcurrency);
        factory.getContainerProperties().setAckMode(ContainerProperties.AckMode.MANUAL_IMMEDIATE);

        factory.setCommonErrorHandler(errorHandler);
        return factory;
    }

    // ==========================================
    // 5. FACTORY 2: BATCH (NHÃ¡ÂºÂ¬N THEO LÃƒâ€)
    // ==========================================
    @Bean("batchFactory")
    public ConcurrentKafkaListenerContainerFactory<String, Object> batchFactory(DefaultErrorHandler errorHandler) {
        Map<String, Object> batchProps = baseConsumerProps();
        // Override giÃƒÂ¡ trÃ¡Â»â€¹ thÃƒÂ nh cÃƒÂ´ng 100% vÃƒÂ¬ ta clone mÃ¡Â»â„¢t Map cÃ¡ÂºÂ¥u hÃƒÂ¬nh mÃ¡Â»â€ºi
        batchProps.put(ConsumerConfig.MAX_POLL_RECORDS_CONFIG, maxPollRecords);

        DefaultKafkaConsumerFactory<String, Object> cf = new DefaultKafkaConsumerFactory<>(batchProps);

        ConcurrentKafkaListenerContainerFactory<String, Object> factory = new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(cf);
        factory.setBatchListener(true);
        factory.setConcurrency(batchConcurrency);
        factory.getContainerProperties().setAckMode(ContainerProperties.AckMode.MANUAL_IMMEDIATE);

        // GÃ¡ÂºÂ¯n Error Handler vÃƒÂ o
        factory.setCommonErrorHandler(errorHandler);
        return factory;
    }

}


