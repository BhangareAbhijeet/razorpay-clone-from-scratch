package com.knk.RozarPayDummy.webhook;

import com.knk.RozarPayDummy.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import javax.naming.Name;
import java.time.Instant;

@Entity
@Table(
        name = "webhooks"
)
public class Webhook extends BaseEntity {
    @Column(nullable = false,length = 48)
    public String eventId;
    @Column(nullable = false,length = 48)
    public String merchantId;
    @Column(length = 100)
    public String url;
    @Column(nullable = false,length = 48)
    public String status="PENDING";
    @Column(nullable = false)
    public int attempts;

    @Column(length = 500)
    public String lastError;

    @Column(nullable = false)
    public Instant nextAttemptAt=Instant.now();
}
