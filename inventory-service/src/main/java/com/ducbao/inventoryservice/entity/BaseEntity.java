package com.ducbao.inventoryservice.entity;

import com.ducbao.inventoryservice.entity.converter.BooleanToNumberConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Version;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.time.LocalDateTime;

@Getter
@Setter
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class) // Tá»± Ä‘á»™ng Ä‘iá»n ngÃ y giá», user
public abstract class BaseEntity {
    // KhÃ´ng Ä‘á»‹nh nghÄ©a @Id á»Ÿ Ä‘Ã¢y vÃ¬ cÃ³ báº£ng dÃ¹ng Long, cÃ³ báº£ng dÃ¹ng UUID (String)

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @CreatedBy
    @Column(name = "created_by", updatable = false)
    private String createdBy;

    @LastModifiedDate
    @Column(name = "modified_at", nullable = false, updatable = false, insertable = false)
    private Instant modifiedAt;

    // Báº¯t buá»™c pháº£i cÃ³ Ä‘á»ƒ chá»‘ng Race Condition khi nhiá»u thread cÃ¹ng sá»­a 1 record
    @Version
    @Column(name = "version")
    private Long version;

    // ThÆ°á»ng dÃ¹ng cho cÆ¡ cháº¿ XÃ³a má»m (Soft Delete)
    @Convert(converter = BooleanToNumberConverter.class)
    @Column(name = "is_deleted", nullable = false)
    private boolean deleted = false;
}

