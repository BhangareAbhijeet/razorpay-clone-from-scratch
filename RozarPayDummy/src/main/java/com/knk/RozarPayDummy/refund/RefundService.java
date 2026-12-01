package com.knk.RozarPayDummy.refund;

import com.knk.RozarPayDummy.Payment.Payment;
import com.knk.RozarPayDummy.Payment.PaymentService;
import com.knk.RozarPayDummy.common.ApiException;
import com.knk.RozarPayDummy.common.Idempotency;
import com.knk.RozarPayDummy.common.Ids;
import com.knk.RozarPayDummy.kafka.EventConsumerService;
import com.knk.RozarPayDummy.kafka.EventService;
import com.knk.RozarPayDummy.merchant.Merchant;
import com.knk.RozarPayDummy.merchant.MerchantService;
import com.knk.RozarPayDummy.transaction.LedgerService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RefundService {
    private final RefundRepository repo;
    private final MerchantService merchantService;
    private final PaymentService paymentService;
    private final EventService eventService;
    private final LedgerService ledgerService;

    public RefundService(RefundRepository repo, MerchantService merchantService, PaymentService paymentService, EventService eventService, LedgerService ledgerService) {
        this.repo = repo;
        this.merchantService = merchantService;
        this.paymentService = paymentService;
        this.eventService = eventService;
        this.ledgerService = ledgerService;
    }

    @Transactional
    public Refund create(String m, String key,  RefundDtos.Create request) {
        Idempotency.validate(key);
        Merchant merchant=merchantService.lock(m);
        Refund old=repo.findByMerchantIdAndIdempotencyKey(m,key).orElse(null);
        if(old!=null){
            if(!old.paymentId.equals(request.paymentId())|| old.amount!=request.amount()){
                throw ApiException.conflict("Idempotency key reused with different refund");
            }
            return old;
        }
        Payment payment=paymentService.get(m,request.paymentId());
        if(!payment.status.equals("SUCCESS")){
            throw ApiException.conflict("only payment success can be refunded");
        }
        if(request.amount()<1||request.amount()> payment.amount-payment.refunded){
            throw ApiException.conflict("refund exceeds remaining payment amount");
        }
        long before =payment.refunded;
        long after=before+request.amount();
        long feeReturned=(payment.fee*after/payment.amount)-(payment.fee*before/payment.amount);
        long debit=request.amount()-feeReturned;
        if(merchant.balance<debit){
            throw ApiException.conflict("insufficient balance");
        }
        Refund r=new Refund();
        r.id= Ids.next("rfnd");
        r.merchantId=m;
        r.paymentId= payment.id;
        r.idempotencyKey=key;
        r.amount=request.amount();
        payment.refunded=after;
        repo.save(r);
        ledgerService.record(merchant,r.id,"REFUND",-debit);
        eventService.create(m, "refund.created", r.id, r.amount);
        return  r;
    }


    public List<Refund> list(String m){
        return repo.findByMerchantIdOrderByCreatedAtDesc(m);

    }
}
