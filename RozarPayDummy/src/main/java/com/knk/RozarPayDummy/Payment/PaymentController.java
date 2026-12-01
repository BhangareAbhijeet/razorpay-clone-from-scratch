package com.knk.RozarPayDummy.Payment;

import com.knk.RozarPayDummy.merchant.MerchantService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    private final PaymentService paymentService;
    private final MerchantService merchantService;

    public PaymentController(PaymentService paymentService, MerchantService merchantService) {
        this.paymentService = paymentService;
        this.merchantService = merchantService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Payment create(@RequestHeader("X-Api-Key") String key,
                          @RequestHeader("idempotency-key") String ik,
                          @Valid @RequestBody PaymentDtos.Create r

    ){
        return paymentService.create(merchantService.authenticate(key).id,ik,r);
    }
    @GetMapping("/{id}")
    public Payment get(@RequestHeader("X-Api-Key") String key,@PathVariable String id){
        return paymentService.get(merchantService.authenticate(key).id,id);
    }
    @RequestMapping(value = "/{id}/process", method = {RequestMethod.GET, RequestMethod.POST})
    public Payment process(@RequestHeader("X-Api-Key") String key,@PathVariable String id){
        return paymentService.process(merchantService.authenticate(key).id,id);
    }
    @RequestMapping(value = "/{id}/check", method = {RequestMethod.GET, RequestMethod.POST})
    public Payment check(@RequestHeader("X-Api-Key") String key,@PathVariable String id){
        return paymentService.reconcile(merchantService.authenticate(key).id,id);
    }

}
