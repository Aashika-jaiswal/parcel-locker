package com.example.parcel.locker;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
public interface ParcelRepository extends JpaRepository<Parcel, Long> {
    List<Parcel> findByStatusAndExpiresAtBefore(Parcel.Status status, LocalDateTime time);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("select p from Parcel p where p.id = :id")
Optional<Parcel> lockById(@Param("id") Long id);
}
