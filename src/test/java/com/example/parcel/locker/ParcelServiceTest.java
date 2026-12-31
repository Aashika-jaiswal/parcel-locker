package com.example.parcel.locker;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

class ParcelServiceTest {

    // fake repositories: no real database needed
    LockerRepository lockers = mock(LockerRepository.class);
    ParcelRepository parcels = mock(ParcelRepository.class);
    PickupCodeRepository codes = mock(PickupCodeRepository.class);
    UserRepository users = mock(UserRepository.class);
    PaymentRepository payments = mock(PaymentRepository.class);

    ParcelService service = new ParcelService(lockers, parcels, codes, users, payments);

    @Test
    void mediumParcelNeverGoesIntoSmallLocker() {
        // 1. arrange
        User agent = new User();
        agent.setRole(User.Role.agent);
        when(users.findById(8L)).thenReturn(Optional.of(agent));
        when(users.existsById(1L)).thenReturn(true);

        Locker large = new Locker();
        when(lockers.lockFreeLocker("medium")).thenReturn(Optional.empty());
        when(lockers.lockFreeLocker("large")).thenReturn(Optional.of(large));
        when(parcels.save(any())).thenAnswer(call -> call.getArgument(0));

        // 2. act
        service.dropOff(1L, 8L, Locker.Size.medium);

        // 3. assert
        verify(lockers, never()).lockFreeLocker("small");
        assertEquals(Locker.Status.occupied, large.getStatus());
    }

    @Test
void strangerCannotExtendParcel() {
    // arrange: a parcel that belongs to user 1
    Parcel parcel = new Parcel();
    parcel.setRecipientId(1L);
    when(parcels.lockById(40L)).thenReturn(Optional.of(parcel));

    // act + assert: user 8 tries, and we expect an error
    ResponseStatusException error = assertThrows(ResponseStatusException.class,
            () -> service.extend(40L, 8L, 2, "abc"));

    assertEquals(HttpStatus.FORBIDDEN, error.getStatusCode());
    verify(payments, never()).save(any());   // no money taken
}


}
