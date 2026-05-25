package com.ducbao.notificationservice.config.redis;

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
     * Tá»‘i Æ°u ObjectMapper cho JSON (Xá»­ lÃ½ LocalDate vÃ  Polymorphism)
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
    // 1. KHá»žI Táº O REDISSON CLIENT (CORE)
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

        // Báº®T BUá»˜C: Sá»­ dá»¥ng JsonJacksonCodec vá»›i custom ObjectMapper Ä‘á»ƒ lÆ°u dá»¯ liá»‡u dÆ°á»›i dáº¡ng JSON sáº¡ch.
        // Náº¿u khÃ´ng cÃ³ dÃ²ng nÃ y, Redisson sáº½ dÃ¹ng chuáº©n nhá»‹ phÃ¢n máº·c Ä‘á»‹nh, khÃ´ng Ä‘á»c Ä‘Æ°á»£c trÃªn GUI.
        config.setCodec(new JsonJacksonCodec(customObjectMapper()));

        return Redisson.create(config);
    }
}

