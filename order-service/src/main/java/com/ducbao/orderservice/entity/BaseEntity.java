package com.ducbao.orderservice.entity;

import com.ducbao.orderservice.entity.converter.BooleanToNumberConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Version;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;

@Getter
@Setter
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class) // Tự động điền ngày giờ, user
public abstract class BaseEntity {
    // Không định nghĩa @Id ở đây vì có bảng dùng Long, có bảng dùng UUID (String)

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    @JdbcTypeCode(SqlTypes.TIMESTAMP)
    private Instant createdAt;

    @CreatedBy
    @Column(name = "created_by", updatable = false)
    private String createdBy;

    @LastModifiedDate
    @Column(name = "modified_at", nullable = false, updatable = false, insertable = false)
    @JdbcTypeCode(SqlTypes.TIMESTAMP)
    private Instant modifiedAt;

    // Bắt buộc phải có để chống Race Condition khi nhiều thread cùng sửa 1 record
    @Version
    @Column(name = "version")
    private Long version;

    // Thường dùng cho cơ chế Xóa mềm (Soft Delete)
    @Column(name = "is_deleted", nullable = false)
    @Convert(converter = BooleanToNumberConverter.class)
    private Boolean deleted = false;
}
