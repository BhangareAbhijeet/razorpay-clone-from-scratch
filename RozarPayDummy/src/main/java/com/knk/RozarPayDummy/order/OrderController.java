package com.knk.RozarPayDummy.order;

import com.knk.RozarPayDummy.merchant.MerchantDtos;
import com.knk.RozarPayDummy.merchant.MerchantService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService service;

    private final MerchantService merchantService;

    public OrderController(OrderService service, MerchantService merchantService) {
        this.service = service;
        this.merchantService = merchantService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentOrder create(@RequestHeader("X-Api-Key") String key, @Valid @RequestBody OrderDtos.Create c){
        return service.create(merchantService.authenticate(key).id,c);
    }
    @GetMapping
    public List<PaymentOrder> list(@RequestHeader("X-Api-Key") String key){
        return service.list(merchantService.authenticate(key).id);
    }

    @GetMapping("/{id}")
    public PaymentOrder get(@RequestHeader("X-Api-Key") String key,@PathVariable String id){
        return service.get(merchantService.authenticate(key).id,id);
    }


}
