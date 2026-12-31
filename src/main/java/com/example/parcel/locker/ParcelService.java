package com.example.parcel.locker;

import java.lang.*;
import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
@Service
public class ParcelService {

    private static final Logger log = LoggerFactory.getLogger(ParcelService.class);
    private static final BigDecimal FEE_PER_DAY = new BigDecimal("20");
private final SecureRandom random = new SecureRandom();
private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

private final LockerRepository lockers;
private final ParcelRepository parcels;
private final PickupCodeRepository codes;
private final UserRepository users;
private final PaymentRepository payments;


public ParcelService(LockerRepository lockers, ParcelRepository parcels,
                     PickupCodeRepository codes, UserRepository users, PaymentRepository payments) {
    this.lockers = lockers;
    this.parcels = parcels;
    this.codes = codes;
    this.users = users;
    this.payments=payments;
}

    @Transactional(isolation = Isolation.READ_COMMITTED)

    public Parcel dropOff(Long recipientId, Long agentId, Locker.Size size) {
        // check for the role of the agent,
       User agent = users.findById(agentId)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "unknown agent"));
        if (agent.getRole() != User.Role.agent) {
    throw new ResponseStatusException(HttpStatus.FORBIDDEN, "only agents can drop parcels");
}
// your turn: if the recipient does not exist, throw 404 "recipient not found"
       if (!users.existsById(recipientId)) {
    throw new ResponseStatusException(HttpStatus.NOT_FOUND, "recipient not found");
}

        Locker locker=findBestFit(size);
        locker.setStatus(Locker.Status.occupied);
        lockers.save(locker);

        Parcel parcel=new Parcel();
        parcel.setRecipientId(recipientId);
        parcel.setAgentId(agentId);
        parcel.setLockerId(locker.getId());
        parcel.setDroppedAt(LocalDateTime.now());
        parcel.setExpiresAt(LocalDateTime.now().plusHours(48));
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
            Optional<Locker> found = lockers.lockFreeLocker(s.name());
            if(found.isPresent()){
                return found.get();
            }
        }
        throw new ResponseStatusException(HttpStatus.CONFLICT, "no locker available");
    }
   @Transactional(noRollbackFor = ResponseStatusException.class)
public Parcel pickUp(Long parcelId, String otp) {
    Parcel parcel = parcels.findById(parcelId)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "parcel not found"));

    if (parcel.getStatus() != Parcel.Status.waiting) {
        throw new ResponseStatusException(HttpStatus.CONFLICT, "parcel is not waiting");
    }

    PickupCode code = codes.findByParcelId(parcelId)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT, "no code for parcel"));

    if (code.getAttempts() >= 3) {
        throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "too many attempts");
    }
    if (parcel.getExpiresAt().isBefore(LocalDateTime.now())) {
    throw new ResponseStatusException(HttpStatus.GONE, "parcel deadline passed");
}
    
    if (!encoder.matches(otp, code.getCodeHash())) {
        code.setAttempts(code.getAttempts() + 1);
        codes.save(code);
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "wrong code");
    }

    parcel.setStatus(Parcel.Status.collected);
    parcel.setPickedUpAt(LocalDateTime.now());

    Locker locker = lockers.findById(parcel.getLockerId()).orElseThrow();
    locker.setStatus(Locker.Status.available);
    lockers.save(locker);

    return parcels.save(parcel);
}

@Scheduled(fixedRate = 60000)   // runs every minute
@Transactional
public void expireOldParcels() {
    // 1. expiry limit is settign to 48hrs
    LocalDateTime now = LocalDateTime.now();
    List<Parcel> oldParcels = parcels.findByStatusAndExpiresAtBefore(Parcel.Status.waiting, now);

    // 2. set each one's status to expired
    for (Parcel parcel:oldParcels) {
        parcel.setStatus(Parcel.Status.expired);
    }

    // 3. save them
    parcels.saveAll(oldParcels);
}

@Transactional
public Parcel removeExpired(Long parcelId, Long userId) {
    
    User user = users.findById(userId)
    .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "unknown user"));
    // if role is not admin throw 403
    if (user.getRole() != User.Role.admin) {
        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "only admin can remove expired parcels");
    }
    // 1. look for the parcel,or throw 404
    Parcel parcel=parcels.findById(parcelId)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "sorry dear , we didnt find your parcel"));

    // 2. if status is not expired, throw 409
    if (parcel.getStatus()!=Parcel.Status.expired) {
        throw new ResponseStatusException(HttpStatus.CONFLICT, "Be happy ! your parcel is not expired");
    }

    // 3. set status to returned
    parcel.setStatus(Parcel.Status.returned);

    // 4. make its locker available and save it
    Locker locker=lockers.findById(parcel.getLockerId()).orElseThrow();
    locker.setStatus(Locker.Status.available);
    lockers.save(locker);

    // 5. save and return the parcel
    return parcels.save(parcel);

    
}
@Transactional(isolation= Isolation.READ_COMMITTED)
public Parcel extend(Long parcelId, Long userId, int days, String idempotencyKey) {
    // 1. days must be 1 to 7, else 400 (BAD_REQUEST)
    if(days<1|| days>7){
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "days must be between 1 and 7");

    }
    //which line reads the new method
    Optional<Parcel> lockedParcel = parcels.lockById(parcelId);
    // 2. find the parcel, or 404
    Parcel parcel=lockedParcel
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "parcel not found"));
    // 3. if parcel.getRecipientId() is not userId, 403
    if(!parcel.getRecipientId().equals(userId)){
        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "you are not the recipient of this parcel");
    }
    // same key again = already paid, so change nothing
if (payments.existsByParcelIdAndIdempotencyKey(parcelId, idempotencyKey)) {
    return parcel;
}

    // 4. if status is not waiting, 409
    if(parcel.getStatus()!=Parcel.Status.waiting){
        throw new ResponseStatusException(HttpStatus.CONFLICT, "parcel is not waiting");
    }
    // 5. if expiresAt is before now, 410 (GONE)
    if(parcel.getExpiresAt().isBefore(LocalDateTime.now())){
        throw new ResponseStatusException(HttpStatus.GONE, "parcel has already expired");
    }

    // 6. total days already bought
    int bought = payments.findByParcelIdAndStatus(parcelId, Payment.Status.success)
            .stream().mapToInt(Payment::getDays).sum();
    //    if bought + days is more than 7, 409
    if(bought+days>7){
        throw new ResponseStatusException(HttpStatus.CONFLICT, "you can only extend for a total of 7 days");
    }
    
    BigDecimal totalFee = FEE_PER_DAY.multiply(BigDecimal.valueOf(days));

    // 8. create a Payment: parcelId, days, amount, status success
    Payment payment = new Payment();
    payment.setParcelId(parcelId);
    payment.setDays(days);
    payment.setAmount(totalFee);
    payment.setStatus(Payment.Status.success);
    // 9. save the payment
    payment.setIdempotencyKey(idempotencyKey);
   
    payments.save(payment);
    // 10. move the deadline forward by 'days'
    parcel.setExpiresAt(parcel.getExpiresAt().plusDays(days));
    // 11. save and return the parcel
    return parcels.save(parcel);
}
}

    





