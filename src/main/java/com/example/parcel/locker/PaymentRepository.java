package com.example.parcel.locker;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByParcelIdAndStatus(Long parcelId, Payment.Status status);
    boolean existsByParcelIdAndIdempotencyKey(Long parcelId, String idempotencyKey);
}
