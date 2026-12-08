package com.academicerp.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * One place for the date format shown to users: dd/MM/yyyy (e.g. 08/12/2026).
 * Used on the PDF receipt and in error messages.
 * (JSON between React and Spring still uses the standard yyyy-MM-dd; React shows it as dd/mm/yyyy.)
 */
public class DisplayDate {

    private static final DateTimeFormatter DISPLAY_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private DisplayDate() {
        // only static methods
    }

    public static String format(LocalDate date) {
        if (date == null) {
            return "-";
        }
        return date.format(DISPLAY_FORMAT);
    }
}
