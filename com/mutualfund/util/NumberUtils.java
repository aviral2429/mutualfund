package com.mutualfund.util;

import java.text.DecimalFormat;

/**
 * Utility class for number operations
 */
public class NumberUtils {

    private static final DecimalFormat CURRENCY_FORMAT = new DecimalFormat("#,##0.00");
    private static final DecimalFormat PERCENTAGE_FORMAT = new DecimalFormat("#,##0.00'%'");

    /**
     * Format a number as currency
     *
     * @param value Number value
     * @return Formatted currency string
     */
    public static String formatCurrency(double value) {
        return "₹" + CURRENCY_FORMAT.format(value);
    }

    /**
     * Format a number as percentage
     *
     * @param value Number value
     * @return Formatted percentage string
     */
    public static String formatPercentage(double value) {
        return PERCENTAGE_FORMAT.format(value);
    }

    /**
     * Calculate percentage change between two values
     *
     * @param oldValue Original value
     * @param newValue New value
     * @return Percentage change
     */
    public static double calculatePercentageChange(double oldValue, double newValue) {
        if (oldValue == 0) {
            return 0;
        }
        return ((newValue - oldValue) / oldValue) * 100;
    }

    /**
     * Parse a currency string to a double value
     *
     * @param currencyStr Currency string
     * @return Parsed double value
     * @throws NumberFormatException If the string cannot be parsed
     */
    public static double parseCurrency(String currencyStr) throws NumberFormatException {
        // Remove currency symbol and commas
        String cleanStr = currencyStr.replace("₹", "").replace(",", "").trim();
        return Double.parseDouble(cleanStr);
    }
}