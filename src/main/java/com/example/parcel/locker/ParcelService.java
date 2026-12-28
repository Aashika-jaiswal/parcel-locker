package com.example.parcel.locker;

import java.lang.*;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ParcelService {

    private static final Logger log = LoggerFactory.getLogger(ParcelService.class);
private final SecureRandom random = new SecureRandom();
private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

private final LockerRepository lockers;
private final ParcelRepository parcels;
private final PickupCodeRepository codes;

public ParcelService(LockerRepository lockers, ParcelRepository parcels,
                     PickupCodeRepository codes) {
    this.lockers = lockers;
    this.parcels = parcels;
    this.codes = codes;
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
        Parcel saved = parcels.save(parcel);    // now it has an id
        createCode(saved.getId());
        return saved;
    }
    private void createCode(Long parcelId) {
    String otp = String.format("%06d", random.nextInt(1_000_000));

    PickupCode code = new PickupCode();
    code.setParcelId(parcelId);
    code.setCodeHash(encoder.encode(otp));
    code.setExpiresAt(LocalDateTime.now().plusHours(48));
    codes.save(code);

    log.info("OTP for parcel {} is {}", parcelId, otp);  // only for testing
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
    @Transactional
public Parcel pickUp(Long parcelId) {
    Parcel parcel=parcels.findById(parcelId)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Sorry ! but sadly not found"));

    // 1. if status is not waiting, throw CONFLICT
    if (parcel.getStatus()!=Parcel.Status.waiting) {
        throw new ResponseStatusException(HttpStatus.CONFLICT, "rn sorry but the parcel is not waiting for pickup");
    }

    // 2. mark it collected and set the pickup time
    parcel.setStatus(Parcel.Status.collected);
    parcel.setPickedUpAt(LocalDateTime.now());

    // 3. find its locker, make it available, save it
    Locker locker=lockers.findById(parcel.getLockerId())
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "locker not found"));
    locker.setStatus(Locker.Status.available);
    lockers.save(locker);

    // 4. save and return the parcel
    return parcels.save(parcel);
}

    
}




