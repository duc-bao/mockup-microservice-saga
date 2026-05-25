package com.ducbao.inventoryservice.config.jpa;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

import java.util.Optional;

@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorProvider") // Báº­t Auditing vÃ  chá»‰ Ä‘á»‹nh Bean láº¥y user
public class JpaAuditConfig {
    @Bean
    public AuditorAware<String> auditorProvider() {
        return () -> {
            // Thá»±c táº¿ á»Ÿ Ä‘Ã¢y báº¡n sáº½ láº¥y tá»« Spring Security Context
            // VÃ­ dá»¥: return Optional.ofNullable(SecurityContextHolder.getContext().getAuthentication().getName());

            // Giáº£ láº­p chÆ°a cÃ³ Security:
            return Optional.of("system");
        };
    }
}

