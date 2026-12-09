package dev.galib.arenadesk.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.galib.arenadesk.model.Booking;
import dev.galib.arenadesk.model.BookingStatus;
import dev.galib.arenadesk.model.PaymentMethod;
import dev.galib.arenadesk.model.PaymentStatus;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BookingServiceTest {
    private TestFixtures fx;
    private BookingService service;
    private final LocalDate tomorrow = TestFixtures.TODAY.plusDays(1);

    @BeforeEach
    void setUp() {
        fx = new TestFixtures();
        service = fx.bookings();
    }

    private BookingRequest req(LocalDate day, int startH, int startM, int endH, int endM) {
        return new BookingRequest(fx.court.id(), fx.standard.id(), day, LocalTime.of(startH, startM),
                LocalTime.of(endH, endM), false, null, null);
    }

    @Test
    void createsConfirmedBookingWithPendingPayment() {
        Booking b = service.create(req(tomorrow, 10, 0, 11, 0), fx.desk);
        assertEquals(BookingStatus.CONFIRMED, b.status());
        assertEquals(PaymentStatus.PENDING, b.paymentStatus());
        assertEquals(20.0, b.total());
        assertTrue(b.reference().startsWith("AD-260611-"));
    }

    @Test
    void rejectsOverlappingBooking() {
        service.create(req(tomorrow, 10, 0, 11, 0), fx.desk);
        ServiceException ex = assertThrows(ServiceException.class,
                () -> service.create(req(tomorrow, 10, 30, 11, 30), fx.desk));
        assertTrue(ex.getMessage().contains("already booked"));
    }

    @Test
    void backToBackBookingsAreAllowed() {
        service.create(req(tomorrow, 10, 0, 11, 0), fx.desk);
        Booking next = service.create(req(tomorrow, 11, 0, 12, 0), fx.desk);
        assertEquals(BookingStatus.CONFIRMED, next.status());
    }

    @Test
    void cancelledBookingFreesTheSlot() {
        Booking b = service.create(req(tomorrow, 10, 0, 11, 0), fx.desk);
        service.cancel(b.id());
        Booking again = service.create(req(tomorrow, 10, 0, 11, 0), fx.desk);
        assertEquals(BookingStatus.CONFIRMED, again.status());
    }

    @Test
    void rejectsPastTimesClosedHoursAndInactiveFacilities() {
        assertThrows(ServiceException.class, () -> service.create(req(TestFixtures.TODAY, 8, 0, 9, 0), fx.desk));
        assertThrows(ServiceException.class, () -> service.create(req(tomorrow, 7, 0, 8, 0), fx.desk));
        assertThrows(ServiceException.class, () -> service.create(new BookingRequest(fx.closed.id(), fx.standard.id(),
                tomorrow, LocalTime.of(10, 0), LocalTime.of(11, 0), false, null, null), fx.desk));
    }

    @Test
    void enforcesHalfHourGridAndLengthLimits() {
        assertThrows(ServiceException.class, () -> service.create(req(tomorrow, 10, 15, 11, 0), fx.desk));
        assertThrows(ServiceException.class, () -> service.create(req(tomorrow, 10, 0, 15, 0), fx.desk));
    }

    @Test
    void cancellingAPaidBookingMarksItRefunded() {
        Booking b = service.create(new BookingRequest(fx.court.id(), fx.standard.id(), tomorrow, LocalTime.of(10, 0),
                LocalTime.of(11, 0), true, PaymentMethod.CARD, null), fx.desk);
        Booking cancelled = service.cancel(b.id());
        assertEquals(PaymentStatus.REFUNDED, cancelled.paymentStatus());
        assertThrows(ServiceException.class, () -> service.cancel(b.id()));
    }

    @Test
    void lifecycleCheckInThenCompleteRequiresPayment() {
        Booking b = service.create(req(TestFixtures.TODAY, 10, 0, 11, 0), fx.desk);
        service.checkIn(b.id());
        assertThrows(ServiceException.class, () -> service.complete(b.id()));
        service.markPaid(b.id(), PaymentMethod.CASH);
        assertEquals(BookingStatus.COMPLETED, service.complete(b.id()).status());
    }

    @Test
    void checkInOnlyOnTheDay() {
        Booking b = service.create(req(tomorrow, 10, 0, 11, 0), fx.desk);
        assertThrows(ServiceException.class, () -> service.checkIn(b.id()));
    }

    @Test
    void rescheduleRecalculatesPriceAndIgnoresItsOwnSlot() {
        Booking b = service.create(req(tomorrow, 10, 0, 11, 0), fx.desk);
        Booking moved = service.reschedule(b.id(), req(tomorrow, 10, 30, 12, 30));
        assertEquals(b.reference(), moved.reference());
        assertEquals(40.0, moved.total());
    }

    @Test
    void freeStartTimesSkipBookedSlots() {
        service.create(req(tomorrow, 10, 0, 11, 0), fx.desk);
        List<LocalTime> free = service.freeStartTimes(fx.court.id(), tomorrow);
        assertFalse(free.contains(LocalTime.of(10, 0)));
        assertFalse(free.contains(LocalTime.of(10, 30)));
        assertTrue(free.contains(LocalTime.of(11, 0)));
        assertEquals(LocalTime.of(21, 30), free.get(free.size() - 1));
    }
}
