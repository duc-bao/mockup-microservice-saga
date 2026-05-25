package com.ducbao.orderservice.config.jpa;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

import java.util.Optional;

@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorProvider") // Bật Auditing và chỉ định Bean lấy user
public class JpaAuditConfig {
    @Bean
    public AuditorAware<String> auditorProvider() {
        return () -> {
            // Thực tế ở đây bạn sẽ lấy từ Spring Security Context
            // Ví dụ: return Optional.ofNullable(SecurityContextHolder.getContext().getAuthentication().getName());

            // Giả lập chưa có Security:
            return Optional.of("system");
        };
    }
}
