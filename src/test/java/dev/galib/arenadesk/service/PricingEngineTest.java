package dev.galib.arenadesk.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.galib.arenadesk.model.Facility;
import dev.galib.arenadesk.model.MembershipTier;
import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.Test;

class PricingEngineTest {
    private final PricingEngine pricing = new PricingEngine();
    private final Facility court = new Facility(1, "Court", "Tennis", 4, 20, true, LocalTime.of(6, 0), LocalTime.of(23, 0));
    private final LocalDate wednesday = LocalDate.of(2026, 6, 10);
    private final LocalDate friday = LocalDate.of(2026, 6, 12);

    @Test
    void offPeakHourCostsTheHourlyRate() {
        PricingEngine.Quote q = pricing.quote(court, wednesday, LocalTime.of(10, 0), LocalTime.of(11, 0), MembershipTier.STANDARD);
        assertEquals(20.0, q.total());
        assertFalse(q.peak());
        assertFalse(q.weekend());
    }

    @Test
    void peakHalfHoursCostTwentyFivePercentMore() {
        // 16:30-17:30 = one off-peak half hour (10) + one peak half hour (12.50)
        PricingEngine.Quote q = pricing.quote(court, wednesday, LocalTime.of(16, 30), LocalTime.of(17, 30), MembershipTier.STANDARD);
        assertEquals(22.50, q.total());
        assertTrue(q.peak());
    }

    @Test
    void weekendAddsTenPercent() {
        PricingEngine.Quote q = pricing.quote(court, friday, LocalTime.of(10, 0), LocalTime.of(12, 0), MembershipTier.STANDARD);
        assertEquals(44.0, q.total());
        assertTrue(q.weekend());
    }

    @Test
    void membershipDiscountIsAppliedLast() {
        PricingEngine.Quote q = pricing.quote(court, friday, LocalTime.of(10, 0), LocalTime.of(12, 0), MembershipTier.GOLD);
        assertEquals(44.0, q.base());
        assertEquals(4.40, q.discount());
        assertEquals(39.60, q.total());
    }

    @Test
    void endBeforeStartIsRejected() {
        assertThrows(ServiceException.class,
                () -> pricing.quote(court, wednesday, LocalTime.of(12, 0), LocalTime.of(11, 0), MembershipTier.STANDARD));
    }
}
