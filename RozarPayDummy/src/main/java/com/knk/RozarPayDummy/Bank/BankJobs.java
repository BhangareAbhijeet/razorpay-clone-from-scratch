package com.knk.RozarPayDummy.Bank;

import com.knk.RozarPayDummy.Payment.Payment;
import com.knk.RozarPayDummy.Payment.PaymentRepository;
import com.knk.RozarPayDummy.Payment.PaymentService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
@ConditionalOnProperty(name="app.jobs-enabled", havingValue = "true")
public class BankJobs {
    private final PaymentRepository repository;
    private final PaymentService service;

    public BankJobs(PaymentRepository repository, PaymentService service) {
        this.repository = repository;
        this.service = service;
    }

    @Scheduled(fixedDelay = 2000)
    public void resolvePending(){
        for(Payment p : repository.findTop50ByStatusAndScenarioAndResolveAtBeforeOrderByCreatedAtAsc("PENDING", "DELAYED_SUCCESS", Instant.now())){
            service.reconcile(p.merchantId, p.id);
        }
    }
}
