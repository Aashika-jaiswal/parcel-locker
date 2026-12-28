package com.example.parcel.locker;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
public interface PickupCodeRepository extends JpaRepository<PickupCode, Long> {
    Optional<PickupCode> findByParcelId(Long parcelId);
}
