package com.windyc.community.common.entity;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.data.annotation.LastModifiedDate;

import java.time.LocalDate;

@Getter
@MappedSuperclass
public abstract class BaseTimeEntity extends CreatedOnlyEntity {

    @UpdateTimestamp
    @Column(nullable = false, updatable = true)
    protected LocalDate updatedAt;
}
