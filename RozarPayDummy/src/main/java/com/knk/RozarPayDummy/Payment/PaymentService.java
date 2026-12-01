package com.knk.RozarPayDummy.Payment;

import com.knk.RozarPayDummy.Bank.MockBankService;
import com.knk.RozarPayDummy.common.ApiException;
import com.knk.RozarPayDummy.common.Idempotency;
import com.knk.RozarPayDummy.common.Ids;
import com.knk.RozarPayDummy.kafka.EventConsumerService;
import com.knk.RozarPayDummy.kafka.EventService;
import com.knk.RozarPayDummy.merchant.Merchant;
import com.knk.RozarPayDummy.merchant.MerchantService;
import com.knk.RozarPayDummy.order.OrderService;
import com.knk.RozarPayDummy.order.PaymentOrder;
import com.knk.RozarPayDummy.order.PaymentOrderRepository;
import com.knk.RozarPayDummy.transaction.LedgerService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PaymentService {
    private final PaymentOrderRepository repo;
    private final PaymentRepository paymentRepo;
    private final MerchantService merchantService;
    private final OrderService orderService;
    private final MockBankService mockBankService;
    private final EventService eventService;
    private final LedgerService legerService;

    public PaymentService(PaymentOrderRepository repo, PaymentRepository paymentRepo, MerchantService merchantService, OrderService orderService, MockBankService mockBankService, EventService eventService, LedgerService legerService) {
        this.repo = repo;
        this.paymentRepo = paymentRepo;
        this.merchantService = merchantService;
        this.orderService = orderService;
        this.mockBankService = mockBankService;
        this.eventService = eventService;
        this.legerService = legerService;
    }

    public static long fee(long amount){
        return (Math.multiplyExact(amount, 2)+99)/100;
    }
    @Transactional
     public Payment create(String m,String key,PaymentDtos.Create r){
         Idempotency.validate(key);
         merchantService.lock(m);
         Payment existing=paymentRepo.findByMerchantIdAndIdempotencyKey(m,key).orElse(null);
         if(existing!=null){
             if(!existing.orderId.equals(r.orderId())||
                !existing.method.equals(r.method().name())||
                     !existing.scenario.equals(r.scenario().name())
             ){
                 throw ApiException.conflict("idempotency key reused with different request");
             }
             return existing;
         }
         PaymentOrder o=orderService.get(m,r.orderId());
         if(o.status.equals("PAID")||paymentRepo.existsByOrderIdAndStatusIn(o.id, List.of("CREATED","PENDING","SUCCESS"))){
                throw ApiException.conflict("order already paid or has active payment");
         }
         Payment p=new Payment();
         p.id= Ids.next("pay");
         p.merchantId=m;
         p.orderId=o.id;
         p.amount=o.amount;
         p.idempotencyKey=key;
         p.method=r.method().name();
         p.scenario=r.scenario().name();
         return paymentRepo.save(p);


     }
     public Payment get(String m,String id){

         Payment p=paymentRepo.findById(id).orElseThrow(()->ApiException.missing("missing "));
         if(!p.merchantId.equals(m)) throw  ApiException.missing("missing ");
         return p;

     }
    @Transactional
     public Payment process(String m,String id){
        Merchant merchant=merchantService.lock(m);
        Payment p=get(m,id);
        if(!p.status.equals("CREATED")) return p;
        MockBankService.Result result=mockBankService.initiate(p.scenario);
        p.resolveAt = result.resolveAt();
        finish(merchant,p,result.status());
        return p;

     }

     public void finish(Merchant m,Payment p,String status){
        p.status=status;
        if(status.equals("SUCCESS")){
            p.fee=fee(p.amount);
            orderService.get(m.id,p.orderId).status="PAID";
            legerService.record(m, p.id, "PAYMENT", p.amount - p.fee);
            eventService.create(m.id, "payment.success", p.id, p.amount);
        } else if (status.equals("FAILED") || status.equals("FAILURE")) {
            eventService.create(m.id, "payment.failed", p.id, p.amount);
        }
     }

     public List<Payment> list(String m){
        return paymentRepo.findByMerchantIdOrderByCreatedAtDesc(m);
     }
    @Transactional
     public Payment reconcile(String m,String id){
        Merchant merchant=merchantService.lock(m);
        Payment p=get(m,id);
        if(p.status.equals("PENDING")){
            finish(merchant,p,mockBankService.check(p.resolveAt));
        }
        return p;
     }


}
