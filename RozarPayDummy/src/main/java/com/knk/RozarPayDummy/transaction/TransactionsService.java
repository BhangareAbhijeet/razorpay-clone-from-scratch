package com.knk.RozarPayDummy.transaction;

import com.knk.RozarPayDummy.Payment.Payment;
import com.knk.RozarPayDummy.Payment.PaymentService;
import com.knk.RozarPayDummy.common.ApiException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

@Service
public class TransactionsService {
    private final PaymentService  paymentService;
    private final  LedgerEntryRepository repo;

    public TransactionsService(PaymentService paymentService, LedgerEntryRepository repo) {
        this.paymentService = paymentService;
        this.repo = repo;
    }
    public List<Payment> list(String merchant, String status, LocalDate from,LocalDate to){
        if(from!=null&&to!=null&& from.isAfter(to)){
            throw ApiException.bad("from date must not be after to date");

        }
        return paymentService.list(merchant).stream()
                .filter(p->status==null|| status.isBlank()||status.equals(p.status))
                .filter(p->from==null||!p.createdAt.isBefore(from.atStartOfDay(ZoneOffset.UTC).toInstant()))
                .filter(p->to==null||p.createdAt.isBefore(to.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant())).toList();
    }

    public List<LedgerEntry> ledger(String m){
        return repo.findByMerchantIdOrderByCreatedAtDesc(m);
    }
}
