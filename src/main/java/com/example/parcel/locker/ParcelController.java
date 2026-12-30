package com.example.parcel.locker;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@RestController
@RequestMapping("/parcels")
public class ParcelController {

    // what the agent sends
    public record DropRequest(@NotNull Long recipientId,
                              @NotNull Long agentId,
                              @NotNull Locker.Size size) {}

    private final ParcelService service;

    public ParcelController(ParcelService service) {
        this.service = service;
    }

    @PostMapping
    public Parcel drop(@Valid @RequestBody DropRequest request) {
        return service.dropOff(request.recipientId(), request.agentId(), request.size());
    }

    public record PickupRequest(@NotBlank String otp) {}

@PostMapping("/{id}/pickup")
public Parcel pickUp(@PathVariable Long id, @Valid @RequestBody PickupRequest request) {
    return service.pickUp(id, request.otp());
}

@PostMapping("/{id}/remove")
public Parcel removeExpired(@PathVariable Long id,
                            @RequestHeader("X-User-Id") Long userId) {
    return service.removeExpired(id, userId);
}

public record ExtendRequest(@NotNull Integer days) {}

@PostMapping("/{id}/extend")
public Parcel extend(@PathVariable Long id,
                     @RequestHeader("X-User-Id") Long userId,
                     @RequestHeader("Idempotency-Key") String key,
                     @Valid @RequestBody ExtendRequest request) {
    return service.extend(id, userId, request.days(), key);
}

}