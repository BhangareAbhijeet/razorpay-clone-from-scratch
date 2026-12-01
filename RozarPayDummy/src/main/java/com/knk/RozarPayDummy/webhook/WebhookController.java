package com.knk.RozarPayDummy.webhook;

import com.knk.RozarPayDummy.merchant.MerchantService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/webhooks")
public class WebhookController {
    private final WebhookService webhookService;
    private final MerchantService merchantService;

    public WebhookController(WebhookService webhookService, MerchantService merchantService) {
        this.webhookService = webhookService;
        this.merchantService = merchantService;
    }

    @GetMapping
    public List<Webhook> list(@RequestHeader("X-Api-Key") String key) {
        return webhookService.list(merchantService.authenticate(key).id);
    }

    @PostMapping("/{id}/retry")
    public Webhook retry(@RequestHeader("X-Api-Key") String key, @PathVariable String id) {
        return webhookService.retry(merchantService.authenticate(key).id, id);
    }
}
