package com.knk.RozarPayDummy.common;

import jakarta.persistence.Column;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;

import java.time.Instant;

@MappedSuperclass
public class BaseEntity {
    @Id
    @Column
    public String id;
    @Column()
    public Instant createdAt=Instant.now();
}
