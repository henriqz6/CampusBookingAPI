package br.com.henrique.campusbooking.booking;

import br.com.henrique.campusbooking.common.BusinessException;
import br.com.henrique.campusbooking.user.Role;
import org.junit.jupiter.api.*;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;

class BookingPolicyTest {
    private final Clock clock=Clock.fixed(Instant.parse("2026-08-14T12:00:00Z"),ZoneId.of("America/Sao_Paulo"));
    @Test void acceptsValidInterval(){assertDoesNotThrow(()->BookingPolicy.validateInterval(LocalDateTime.of(2026,8,15,10,0),LocalDateTime.of(2026,8,15,11,0),clock,120));}
    @Test void rejectsReversedInterval(){BusinessException ex=assertThrows(BusinessException.class,()->BookingPolicy.validateInterval(LocalDateTime.of(2026,8,15,11,0),LocalDateTime.of(2026,8,15,10,0),clock,120));assertEquals("INVALID_INTERVAL",ex.getCode());}
    @Test void rejectsPastReservation(){assertEquals("RESERVATION_IN_PAST",assertThrows(BusinessException.class,()->BookingPolicy.validateInterval(LocalDateTime.of(2026,8,13,10,0),LocalDateTime.of(2026,8,13,11,0),clock,120)).getCode());}
    @Test void rejectsCrossDayReservation(){assertEquals("CROSS_DAY_RESERVATION",assertThrows(BusinessException.class,()->BookingPolicy.validateInterval(LocalDateTime.of(2026,8,15,23,0),LocalDateTime.of(2026,8,16,0,30),clock,120)).getCode());}
    @Test void validatesOperatingHours(){assertThrows(BusinessException.class,()->BookingPolicy.validateOperatingHours(LocalDateTime.of(2026,8,15,6,0),LocalDateTime.of(2026,8,15,8,0),LocalTime.of(7,0),LocalTime.of(22,0)));assertDoesNotThrow(()->BookingPolicy.validateOperatingHours(LocalDateTime.of(2026,8,15,7,0),LocalDateTime.of(2026,8,15,8,0),LocalTime.of(7,0),LocalTime.of(22,0)));}
    @Test void enforcesFutureLimit(){assertDoesNotThrow(()->BookingPolicy.validateFutureLimit(4,5));assertEquals("FUTURE_LIMIT_REACHED",assertThrows(BusinessException.class,()->BookingPolicy.validateFutureLimit(5,5)).getCode());}
    @Test void approvalPermissionIsExplicit(){assertFalse(BookingPolicy.canApprove(Role.STUDENT));assertTrue(BookingPolicy.canApprove(Role.PROFESSOR));assertTrue(BookingPolicy.canApprove(Role.ADMIN));}
    @Test void detectsRealOverlapButAllowsAdjacentSlots(){LocalDateTime ten=LocalDateTime.of(2026,8,15,10,0);assertTrue(BookingPolicy.overlaps(ten,ten.plusHours(2),ten.plusHours(1),ten.plusHours(3)));assertFalse(BookingPolicy.overlaps(ten,ten.plusHours(1),ten.plusHours(1),ten.plusHours(2)));}
}
