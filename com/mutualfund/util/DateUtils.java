package com.mutualfund.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Utility class for date operations
 */
public class DateUtils {

    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd");
    private static final SimpleDateFormat DATETIME_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    /**
     * Parse a date string in yyyy-MM-dd format
     *
     * @param dateStr Date string
     * @return Parsed Date object
     * @throws ParseException If the date cannot be parsed
     */
    public static Date parseDate(String dateStr) throws ParseException {
        return DATE_FORMAT.parse(dateStr);
    }

    /**
     * Format a Date object to yyyy-MM-dd string
     *
     * @param date Date object
     * @return Formatted date string
     */
    public static String formatDate(Date date) {
        if (date == null) {
            return "";
        }
        return DATE_FORMAT.format(date);
    }

    /**
     * Format a Date object to yyyy-MM-dd HH:mm:ss string
     *
     * @param date Date object
     * @return Formatted datetime string
     */
    public static String formatDateTime(Date date) {
        if (date == null) {
            return "";
        }
        return DATETIME_FORMAT.format(date);
    }

    /**
     * Get current date
     *
     * @return Current date
     */
    public static Date getCurrentDate() {
        return new Date();
    }
}