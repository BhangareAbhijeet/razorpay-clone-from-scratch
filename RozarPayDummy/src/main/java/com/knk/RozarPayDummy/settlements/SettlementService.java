package com.knk.RozarPayDummy.settlements;

import com.knk.RozarPayDummy.common.ApiException;
import com.knk.RozarPayDummy.common.Idempotency;
import com.knk.RozarPayDummy.common.Ids;
import com.knk.RozarPayDummy.merchant.Merchant;
import com.knk.RozarPayDummy.merchant.MerchantService;
import com.knk.RozarPayDummy.transaction.LedgerService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SettlementService {
    private final SettlementRepository repo;
    private final MerchantService merchantService;
    private final LedgerService ledger;

    public SettlementService(SettlementRepository repo, MerchantService merchantService, LedgerService ledger) {
        this.repo = repo;
        this.merchantService = merchantService;
        this.ledger = ledger;
    }

    @Transactional
    public Settlement create(String m,String k){
        Idempotency.validate(k);
        Merchant merchant=merchantService.lock(m);
        Settlement old=repo.findByMerchantIdAndIdempotencyKey(m,k).orElse(null);
        if(old!=null) return old;
        if(merchant.balance<=0) throw ApiException.conflict("no available balance");
        Settlement s=new Settlement();
        s.id= Ids.next("stl");
        s.merchantId=m;
        s.idempotencyKey=k;
        s.amount=merchant.balance;
        repo.save(s);
        ledger.record(merchant,s.id,"SETTLEMENT",-s.amount);
        return s;
    }

    public List<Settlement> list(String m){
        return repo.findByMerchantIdOrderByCreatedAtDesc(m);
    }
}
