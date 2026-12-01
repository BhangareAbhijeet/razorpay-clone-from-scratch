package com.knk.RozarPayDummy.transaction;

import com.knk.RozarPayDummy.common.Ids;
import com.knk.RozarPayDummy.merchant.Merchant;
import org.springframework.stereotype.Service;

@Service
public class LedgerService {
    private final LedgerEntryRepository repo;

    public LedgerService(LedgerEntryRepository repo) {
        this.repo = repo;
    }
    public void record(Merchant m,String reference,String type,long delta){
        m.balance=Math.addExact(m.balance,delta);
        LedgerEntry t=new LedgerEntry();
        t.id= Ids.next("txn");
        t.merchantId=m.id;
        t.type=type;
        t.amount=delta;
        t.referenceId=reference;
        t.balanceAfter=m.balance;
        repo.save(t);
    }
}
