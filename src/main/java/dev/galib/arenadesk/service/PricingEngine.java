package dev.galib.arenadesk.service;

import dev.galib.arenadesk.model.Facility;
import dev.galib.arenadesk.model.MembershipTier;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Calculates the price of a slot.
 * <ul>
 *   <li>Each 30-minute block costs half the hourly rate.</li>
 *   <li>Blocks that start inside peak hours (17:00-22:00) cost 25% more.</li>
 *   <li>Friday and Saturday add 10% to the whole slot (weekend in many regions).</li>
 *   <li>The customer's membership tier gives a discount on the result.</li>
 * </ul>
 */
public class PricingEngine {
    public static final LocalTime PEAK_START = LocalTime.of(17, 0);
    public static final LocalTime PEAK_END = LocalTime.of(22, 0);
    static final double PEAK_MULTIPLIER = 1.25;
    static final double WEEKEND_MULTIPLIER = 1.10;

    public record Quote(double base, double discount, double total, boolean peak, boolean weekend) {
    }

    public Quote quote(Facility facility, LocalDate date, LocalTime start, LocalTime end, MembershipTier tier) {
        if (!end.isAfter(start)) {
            throw new ServiceException("End time must be after start time.");
        }
        double halfHour = facility.hourlyRate() / 2.0;
        double base = 0;
        boolean peak = false;
        for (LocalTime t = start; t.isBefore(end); t = t.plusMinutes(30)) {
            boolean inPeak = !t.isBefore(PEAK_START) && t.isBefore(PEAK_END);
            peak |= inPeak;
            base += inPeak ? halfHour * PEAK_MULTIPLIER : halfHour;
        }
        DayOfWeek dow = date.getDayOfWeek();
        boolean weekend = dow == DayOfWeek.FRIDAY || dow == DayOfWeek.SATURDAY;
        if (weekend) {
            base *= WEEKEND_MULTIPLIER;
        }
        base = round(base);
        double discount = round(base * (tier == null ? 0 : tier.discountPercent()) / 100.0);
        return new Quote(base, discount, round(base - discount), peak, weekend);
    }

    static double round(double v) {
        return BigDecimal.valueOf(v).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }
}
