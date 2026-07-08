package com.windyc.community.common.entity;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import org.springframework.data.annotation.LastModifiedDate;

import java.time.LocalDateTime;

@Getter
@MappedSuperclass
public abstract class BaseTimeEntity extends CreatedOnlyEntity {

    @LastModifiedDate
    @Column(nullable = false, updatable = true)
    protected LocalDateTime updatedAt;
}
