package com.ducbao.orderservice.config.redis;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.codec.JsonJacksonCodec;
import org.redisson.config.Config;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RedisConfig {
    @Value("${spring.data.redis.host}")
    private String redisHost;

    @Value("${spring.data.redis.port}")
    private String redisPort;

    @Value("${spring.data.redis.password:}")
    private String redisPassword;

    @Value("${app.redisson.connection.minimum-idle-size}")
    private int minIdleSize;

    @Value("${app.redisson.connection.pool-size}")
    private int poolSize;

    @Value("${app.redisson.connection.timeout}")
    private int timeout;

    @Value("${app.redisson.connection.ping-connection-interval}")
    private int pingInterval;

    /**
     * Tối ưu ObjectMapper cho JSON (Xử lý LocalDate và Polymorphism)
     */
    private ObjectMapper customObjectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.setVisibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.ANY);
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        mapper.activateDefaultTyping(mapper.getPolymorphicTypeValidator(), ObjectMapper.DefaultTyping.NON_FINAL);
        return mapper;
    }

    // ==========================================
    // 1. KHỞI TẠO REDISSON CLIENT (CORE)
    // ==========================================
    @Bean(destroyMethod = "shutdown")
    public RedissonClient redissonClient() {
        Config config = new Config();
        String redisAddress = String.format("redis://%s:%s", redisHost, redisPort);

        config.useSingleServer()
                .setAddress(redisAddress)
                .setPassword(redisPassword.isEmpty() ? null : redisPassword)
                .setConnectionMinimumIdleSize(minIdleSize)
                .setConnectionPoolSize(poolSize)
                .setTimeout(timeout)
                .setPingConnectionInterval(pingInterval);

        // BẮT BUỘC: Sử dụng JsonJacksonCodec với custom ObjectMapper để lưu dữ liệu dưới dạng JSON sạch.
        // Nếu không có dòng này, Redisson sẽ dùng chuẩn nhị phân mặc định, không đọc được trên GUI.
        config.setCodec(new JsonJacksonCodec(customObjectMapper()));

        return Redisson.create(config);
    }
}
