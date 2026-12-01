package com.knk.RozarPayDummy.kafka;

import jakarta.transaction.Transactional;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Service
@ConditionalOnProperty(name="app.kafka-enabled",havingValue = "true")
public class OutBoxPublisher {
    private final EventRepository eventRepository;
    private final KafkaTemplate<String,String> kafka;

    public OutBoxPublisher(EventRepository eventRepository, KafkaTemplate<String, String> kafka) {
        this.eventRepository = eventRepository;
        this.kafka = kafka;
    }

    @Transactional
    public void publish(String id) throws ExecutionException, InterruptedException, TimeoutException {
        Event e=eventRepository.lockById(id).orElseThrow();
        if(e.publishedAt!=null) return;
        kafka.send(KafkaConfig.TOPIC,e.merchantId,e.id).get(12, TimeUnit.SECONDS);
        e.publishedAt= Instant.now();




    }
}
