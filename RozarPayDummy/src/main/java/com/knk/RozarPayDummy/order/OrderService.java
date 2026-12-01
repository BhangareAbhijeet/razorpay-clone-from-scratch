package com.knk.RozarPayDummy.order;

import com.knk.RozarPayDummy.common.ApiException;
import com.knk.RozarPayDummy.common.Ids;
import com.knk.RozarPayDummy.merchant.MerchantService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrderService {
    private final PaymentOrderRepository repo;
    private final MerchantService merchantService;

    public OrderService(PaymentOrderRepository repo, MerchantService merchantService) {
        this.repo = repo;
        this.merchantService = merchantService;
    }
    @Transactional
    public PaymentOrder create(String merchantId,OrderDtos.Create r){
        merchantService.lock(merchantId);
        PaymentOrder o=new PaymentOrder();
        o.id= Ids.next("order");
        o.merchantId=merchantId;
        o.amount=r.amount();
        o.receipt=r.receipt();
        return repo.save(o);

    }
    public PaymentOrder get(String merchantId,String id){


        PaymentOrder o = repo.findById(id).orElseThrow(() -> ApiException.missing("missing id"));
        if(!o.merchantId.equals(merchantId)) throw ApiException.missing("api miss mathched");
        return o;
    }

    public List<PaymentOrder> list(String merchantId){
        return repo.findByMerchantIdOrderByCreatedAtDesc(merchantId);
    }

}
