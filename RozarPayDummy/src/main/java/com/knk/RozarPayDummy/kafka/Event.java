package com.knk.RozarPayDummy.kafka;

import com.knk.RozarPayDummy.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;

@Entity
@Table(
        name = "events"
)
public class Event extends BaseEntity {
    @Column(nullable = false,length = 48)
    public String merchantId;

    @Column(nullable = false,length = 48)
    public String type;

    @Column(nullable = false,columnDefinition = "TEXT")
    public String payload;

    public Instant publishedAt;
    public Instant consumedAt;


}
