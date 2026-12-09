package dev.galib.arenadesk.ui.components;

/** Table column type rendered as a progress bar. */
public record Percent(double value) implements Comparable<Percent> {
    @Override
    public int compareTo(Percent o) {
        return Double.compare(value, o.value);
    }

    @Override
    public String toString() {
        return String.format("%.0f%%", value);
    }
}
