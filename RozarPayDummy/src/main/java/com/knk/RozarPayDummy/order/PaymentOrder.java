package com.knk.RozarPayDummy.order;

import com.knk.RozarPayDummy.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name="orders")
public class PaymentOrder extends BaseEntity {
    @Column(nullable = false,length = 45)
    public String merchantId;
    @Column(nullable = false)
    public Long amount;
    @Column(nullable = false,length = 3)
    public String currency="INR";
    @Column(nullable = false,length = 100)
    public String receipt="INR";
    @Column(nullable = false,length = 20)
    public String status="CREATED";

}
