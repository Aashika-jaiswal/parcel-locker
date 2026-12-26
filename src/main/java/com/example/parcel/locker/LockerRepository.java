package com.example.parcel.locker;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
public interface LockerRepository extends JpaRepository<Locker, Long> {
    Optional<Locker> findFirstBySizeAndStatus(Locker.Size size, Locker.Status status);
}
