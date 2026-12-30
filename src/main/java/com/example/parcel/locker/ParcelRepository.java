package com.example.parcel.locker;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
public interface ParcelRepository extends JpaRepository<Parcel, Long> {
    List<Parcel> findByStatusAndExpiresAtBefore(Parcel.Status status, LocalDateTime time);
}
