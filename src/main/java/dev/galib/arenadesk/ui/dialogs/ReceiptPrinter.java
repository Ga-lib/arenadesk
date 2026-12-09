package dev.galib.arenadesk.ui.dialogs;

import dev.galib.arenadesk.model.BookingView;
import dev.galib.arenadesk.ui.components.Money;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.awt.print.PrinterJob;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Prints a booking receipt (choose a PDF printer to save it as PDF). */
public final class ReceiptPrinter implements Printable {
    private final BookingView v;
    private final String venue;

    public ReceiptPrinter(BookingView v, String venue) {
        this.v = v;
        this.venue = venue;
    }

    public static boolean print(BookingView v, String venue) throws java.awt.print.PrinterException {
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setJobName("Receipt " + v.booking().reference());
        job.setPrintable(new ReceiptPrinter(v, venue));
        if (job.printDialog()) {
            job.print();
            return true;
        }
        return false;
    }

    @Override
    public int print(Graphics g, PageFormat pf, int page) {
        if (page > 0) {
            return NO_SUCH_PAGE;
        }
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.translate(pf.getImageableX() + 20, pf.getImageableY() + 30);
        var b = v.booking();
        g2.setColor(Color.BLACK);
        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
        g2.drawString(venue, 0, 0);
        g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        g2.drawString("Booking receipt · " + b.reference(), 0, 20);
        g2.setStroke(new BasicStroke(0.8f));
        g2.drawLine(0, 34, 440, 34);
        int y = 60;
        String[][] rows = {
            {"Customer", v.customer().fullName() + " (" + v.customer().phone() + ")"},
            {"Facility", v.facility().name() + " · " + v.facility().type()},
            {"Date", b.date().format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.US))},
            {"Time", b.start() + " – " + b.end()},
            {"Status", b.status().label()},
            {"Payment", b.paymentStatus().label() + (b.paymentMethod() == null ? "" : " · " + b.paymentMethod())},
        };
        for (String[] r : rows) {
            g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 11));
            g2.drawString(r[0], 0, y);
            g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
            g2.drawString(r[1], 110, y);
            y += 20;
        }
        y += 6;
        g2.drawLine(0, y, 440, y);
        y += 22;
        y = amount(g2, "Price", Money.format(b.basePrice()), y, false);
        y = amount(g2, "Member discount", "−" + Money.format(b.discount()), y, false);
        y = amount(g2, "Total", Money.format(b.total()), y + 4, true);
        g2.setFont(new Font(Font.SANS_SERIF, Font.ITALIC, 10));
        g2.drawString("Thank you for playing with us. Please arrive 10 minutes early.", 0, y + 24);
        return PAGE_EXISTS;
    }

    private static int amount(Graphics2D g2, String label, String value, int y, boolean bold) {
        g2.setFont(new Font(Font.SANS_SERIF, bold ? Font.BOLD : Font.PLAIN, bold ? 14 : 11));
        g2.drawString(label, 0, y);
        int w = g2.getFontMetrics().stringWidth(value);
        g2.drawString(value, 440 - w, y);
        return y + 20;
    }
}
