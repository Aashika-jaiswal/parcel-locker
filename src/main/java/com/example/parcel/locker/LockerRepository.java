package com.example.parcel.locker;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
public interface LockerRepository extends JpaRepository<Locker, Long> {
    Optional<Locker> findFirstBySizeAndStatus(Locker.Size size, Locker.Status status);
    @Query(value = "SELECT * FROM locker FORCE INDEX (idx_locker_size_status) "
             + "WHERE size = :size AND status = 'available' "
             + "ORDER BY id LIMIT 1 FOR UPDATE SKIP LOCKED", nativeQuery = true)
Optional<Locker> lockFreeLocker(@Param("size") String size);
}
