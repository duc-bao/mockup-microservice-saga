package com.ducbao.notificationservice.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "notification")
@Entity
@Builder
public class Notification extends BaseEntity {
    @Id
    private String id;

    @Column(name = "name", length = 512, updatable = true)
    private String name;

    @Column(name = "description", length = 512, updatable = true)
    private String description;
}
