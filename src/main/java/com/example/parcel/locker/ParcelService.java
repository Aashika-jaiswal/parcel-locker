package com.example.parcel.locker;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ParcelService {

    private final LockerRepository lockers;
    private final ParcelRepository parcels;

    public ParcelService(LockerRepository lockers, ParcelRepository parcels) {
        this.lockers=lockers;
        this.parcels=parcels;
    }

    @Transactional
    public Parcel dropOff(Long recipientId, Long agentId, Locker.Size size) {
        Locker locker=findBestFit(size);
        locker.setStatus(Locker.Status.occupied);
        lockers.save(locker);

        Parcel parcel=new Parcel();
        parcel.setRecipientId(recipientId);
        parcel.setAgentId(agentId);
        parcel.setLockerId(locker.getId());
        parcel.setDroppedAt(LocalDateTime.now());
        return parcels.save(parcel);
    }

    private Locker findBestFit(Locker.Size size) {
        for (Locker.Size s : Locker.Size.values()) {   // small, medium, large
            // YOUR TURN:
            if(s.compareTo(size)<0){
                continue; //to small isliye we will skip it 
            }
            Optional<Locker> found= lockers.findFirstBySizeAndStatus(s, Locker.Status.available);
            if(found.isPresent()){
                return found.get();
            }
        }
        throw new ResponseStatusException(HttpStatus.CONFLICT, "no locker available");
    }
}