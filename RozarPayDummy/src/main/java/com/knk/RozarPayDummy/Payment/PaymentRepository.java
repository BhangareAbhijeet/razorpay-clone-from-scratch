package com.knk.RozarPayDummy.Payment;

import com.knk.RozarPayDummy.order.PaymentOrder;
import jakarta.persistence.LockModeType;
import org.apache.catalina.LifecycleState;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment,String> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Payment e where e.id=:id")
    Optional<Payment> lockById(@Param("id") String id);

    Optional<Payment> findByMerchantIdAndIdempotencyKey(String m,String k);
    List<Payment> findByMerchantIdOrderByCreatedAtDesc(String id);
    boolean existsByOrderIdAndStatusIn(String id, Collection<String> statuses);

    List<Payment> findTop50ByStatusAndScenarioAndResolveAtBeforeOrderByCreatedAtAsc(
            String status,
            String scenario,
            Instant now
    );

}
