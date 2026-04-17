package com.spendwise.util;

import java.text.NumberFormat;
import java.util.Locale;

public class CurrencyFormatter {
    public static String format(double amount) {
        NumberFormat nf = NumberFormat.getNumberInstance(new Locale("en", "IN"));
        nf.setMinimumFractionDigits(2);
        nf.setMaximumFractionDigits(2);
        return "Rs. " + nf.format(amount);
    }

    public static String formatShort(double amount) {
        if (amount >= 100000) return String.format("Rs. %.1fL", amount / 100000);
        if (amount >= 1000)   return String.format("Rs. %.1fK", amount / 1000);
        return String.format("Rs. %.0f", amount);
    }
}
