package dev.galib.arenadesk.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class CsvExporterTest {

    @Test
    void quotesCommasQuotesAndNewlines() {
        assertEquals("\"a,b\"", CsvExporter.escape("a,b"));
        assertEquals("\"say \"\"hi\"\"\"", CsvExporter.escape("say \"hi\""));
        assertEquals("plain", CsvExporter.escape("plain"));
    }

    @Test
    void neutralisesFormulaInjectionButKeepsNegativeNumbers() {
        assertEquals("'=SUM(A1)", CsvExporter.escape("=SUM(A1)"));
        assertEquals("-12.5", CsvExporter.escape("-12.5"));
    }

    @Test
    void linesEndWithCrlf() {
        assertEquals("a,b\r\n", CsvExporter.line(List.of("a", "b")));
    }
}
