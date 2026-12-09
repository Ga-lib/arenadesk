package dev.galib.arenadesk.ui.components;

import java.text.NumberFormat;
import java.util.Currency;
import java.util.Locale;

/** Formats amounts in the configured currency. Also used as a table column type. */
public record Money(double amount) implements Comparable<Money> {
    private static NumberFormat format = create(Currency.getInstance("USD"));

    public static void setCurrency(Currency currency) {
        format = create(currency);
    }

    private static NumberFormat create(Currency currency) {
        NumberFormat f = NumberFormat.getCurrencyInstance(Locale.US);
        f.setCurrency(currency);
        f.setMaximumFractionDigits(2);
        f.setMinimumFractionDigits(2);
        return f;
    }

    public static String format(double amount) {
        return format.format(amount);
    }

    /** Short form for chart axes: $1.2k. */
    public static String compact(double amount) {
        String symbol = format.getCurrency().getSymbol(Locale.US);
        if (Math.abs(amount) >= 1000) {
            return symbol + String.format(Locale.US, "%.1fk", amount / 1000);
        }
        return symbol + String.format(Locale.US, "%.0f", amount);
    }

    @Override
    public String toString() {
        return format(amount);
    }

    @Override
    public int compareTo(Money o) {
        return Double.compare(amount, o.amount);
    }
}
