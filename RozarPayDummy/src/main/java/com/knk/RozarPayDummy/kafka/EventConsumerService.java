package com.knk.RozarPayDummy.kafka;

import com.knk.RozarPayDummy.common.Ids;
import com.knk.RozarPayDummy.merchant.Merchant;
import com.knk.RozarPayDummy.merchant.MerchantRepository;
import com.knk.RozarPayDummy.webhook.Webhook;
import com.knk.RozarPayDummy.webhook.WebhookRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class EventConsumerService {
    private final EventRepository repo;
    private final MerchantRepository merchantRepository;
    private final WebhookRepository webhookRepository;

    public EventConsumerService(EventRepository repo, MerchantRepository merchantRepository, WebhookRepository webhookRepository) {
        this.repo = repo;
        this.merchantRepository = merchantRepository;
        this.webhookRepository = webhookRepository;
    }
    @Transactional
    public void consume(String id){
        Event e=repo.lockById(id).orElseThrow();


        if(e.consumedAt!=null) return;
        Merchant m=merchantRepository.findById(e.merchantId).orElseThrow();
        Webhook w=new Webhook();
        w.id= Ids.next("wh");
        w.eventId=e.id;
        w.merchantId=m.id;
        w.url=m.webhookUrl;
        if(w.url==null||w.url.isBlank()){
            w.status="SKIPPED";
            w.lastError="No webhook url configured";

        }
        webhookRepository.save(w);
        e.consumedAt= Instant.now();




    }
}
