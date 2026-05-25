package com.ducbao.inventoryservice.config.kafka;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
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
public class KafkaConfiguration {
    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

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

    // ==========================================
    // 1. PRODUCER CONFIG - Tá»° Äá»˜NG MAP OBJECT & KIá»‚M SOÃT RETRY
    // ==========================================
    @Bean
    public ProducerFactory<String, Object> producerFactory() {
        Map<String, Object> props = new HashMap<>();
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        // Key luÃ´n lÃ  String (VD: orderId) Ä‘á»ƒ Ä‘áº£m báº£o cÃ¡c event cÃ¹ng orderId vÃ o cÃ¹ng 1 partition
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        // Value dÃ¹ng JsonSerializer cá»§a Spring Kafka Ä‘á»ƒ tá»± Ä‘á»™ng convert Java Object -> JSON String
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);

        // --- KIá»‚M SOÃT RETRY AN TOÃ€N ---
        props.put(ProducerConfig.ACKS_CONFIG, "all");
        props.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, "true");// Äáº£m báº£o khÃ´ng bá»‹ duplicate message khi retry

        // Váº«n set MAX_VALUE Ä‘á»ƒ retry tá»‘i Ä‘a, NHÆ¯NG...
        props.put(ProducerConfig.RETRIES_CONFIG, Integer.MAX_VALUE);
        // ... bá»‹ giá»›i háº¡n bá»Ÿi delivery.timeout.ms. Sau thá»i gian nÃ y (VD 2 phÃºt) mÃ  váº«n lá»—i thÃ¬ sáº½ nÃ©m Exception (TimeoutException) thay vÃ¬ retry mÃ£i mÃ£i.
        props.put(ProducerConfig.DELIVERY_TIMEOUT_MS_CONFIG, deliveryTimeoutMs);
        // Thá»i gian chá» cho má»—i vÃ²ng gá»i (call) lÃªn broker
        props.put(ProducerConfig.REQUEST_TIMEOUT_MS_CONFIG, requestTimeoutMs);
        //uy Ä‘á»‹nh thá»i gian (tÃ­nh báº±ng mili-giÃ¢y) mÃ  Producer sáº½ cá»‘ tÃ¬nh "nÃ¡n láº¡i" chá» Ä‘á»£i trÆ°á»›c khi thá»±c sá»± gá»­i má»™t gÃ³i (batch) message Ä‘i
        props.put(ProducerConfig.LINGER_MS_CONFIG, requestTimeoutMs);

        return new DefaultKafkaProducerFactory<>(props);
    }

    @Bean
    public KafkaTemplate<String, Object> kafkaTemplate() {
        return new KafkaTemplate<>(producerFactory());
    }
    // ==========================================
    // 2. Cáº¤U HÃŒNH CONSUMER Gá»C (DÃ™NG CHUNG)
    // ==========================================
    private Map<String, Object> baseConsumerProps() {
        Map<String, Object> props = new HashMap<>();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);

        // Nháº¥t quÃ¡n dÃ¹ng Cáº¥u hÃ¬nh qua Map thay vÃ¬ nhá»“i vÃ o Constructor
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

    // ==========================================
    // 3. Xá»¬ LÃ Lá»–I NGHIá»†P Vá»¤ & DEAD LETTER TOPIC (DLT)
    // ==========================================
    @Bean
    public DefaultErrorHandler errorHandler(KafkaTemplate<String, Object> kafkaTemplate) {
        // Recoverer: Khi má»i retry Ä‘á»u tháº¥t báº¡i, Ä‘áº©y message sang topic cÃ³ háº­u tá»‘ ".DLT"
        // VÃ­ dá»¥: topic gá»‘c lÃ  "order-events" -> lá»—i sáº½ vÃ o "order-events.DLT"
        DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(kafkaTemplate);

        // BackOff: Thá»­ láº¡i (retry) tá»‘i Ä‘a 3 láº§n, má»—i láº§n cÃ¡ch nhau 2 giÃ¢y (2000ms)
        FixedBackOff backOff = new FixedBackOff(2000L, 3L);

        DefaultErrorHandler errorHandler = new DefaultErrorHandler(recoverer, backOff);

        // Bá» qua retry ngay láº­p tá»©c vá»›i cÃ¡c lá»—i khÃ´ng thá»ƒ cá»©u vÃ£n (VD: Lá»—i validate dá»¯ liá»‡u)
        errorHandler.addNotRetryableExceptions(IllegalArgumentException.class);

        return errorHandler;
    }
    // ==========================================
    // 4. FACTORY 1: SINGLE (NHáº¬N ÄÆ N Láºº)
    // ==========================================
    @Bean("singleFactory")
    public ConcurrentKafkaListenerContainerFactory<String, Object> singleFactory(DefaultErrorHandler errorHandler) {
        Map<String, Object> singleProps = baseConsumerProps();
        // CÃ³ thá»ƒ Ä‘Ã¨ config riÃªng cho Single á»Ÿ Ä‘Ã¢y náº¿u muá»‘n
        singleProps.put(ConsumerConfig.MAX_POLL_RECORDS_CONFIG, 1);

        DefaultKafkaConsumerFactory<String, Object> cf = new DefaultKafkaConsumerFactory<>(singleProps);

        ConcurrentKafkaListenerContainerFactory<String, Object> factory = new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(cf);
        factory.setConcurrency(singleConcurrency);
        factory.getContainerProperties().setAckMode(ContainerProperties.AckMode.MANUAL_IMMEDIATE);

        // Gáº¯n Error Handler vÃ o
        factory.setCommonErrorHandler(errorHandler);
        return factory;
    }

    // ==========================================
    // 5. FACTORY 2: BATCH (NHáº¬N THEO LÃ”)
    // ==========================================
    @Bean("batchFactory")
    public ConcurrentKafkaListenerContainerFactory<String, Object> batchFactory(DefaultErrorHandler errorHandler) {
        Map<String, Object> batchProps = baseConsumerProps();
        // Override giÃ¡ trá»‹ thÃ nh cÃ´ng 100% vÃ¬ ta clone má»™t Map cáº¥u hÃ¬nh má»›i
        batchProps.put(ConsumerConfig.MAX_POLL_RECORDS_CONFIG, maxPollRecords);

        DefaultKafkaConsumerFactory<String, Object> cf = new DefaultKafkaConsumerFactory<>(batchProps);

        ConcurrentKafkaListenerContainerFactory<String, Object> factory = new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(cf);
        factory.setBatchListener(true);
        factory.setConcurrency(batchConcurrency);
        factory.getContainerProperties().setAckMode(ContainerProperties.AckMode.MANUAL_IMMEDIATE);

        // Gáº¯n Error Handler vÃ o
        factory.setCommonErrorHandler(errorHandler);
        return factory;
    }

}

