package com.cafemanagement.util;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Tiện ích định dạng tiền tệ và ngày giờ (an toàn đa luồng)
 */
public class FormatUtil {
    private static final DecimalFormat CURRENCY_FORMAT;
    private static final SimpleDateFormat DATE_TIME_FORMAT = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("dd/MM/yyyy");

    static {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.forLanguageTag("vi-VN"));
        symbols.setGroupingSeparator('.');
        symbols.setDecimalSeparator(',');
        CURRENCY_FORMAT = new DecimalFormat("#,##0 'VNĐ'", symbols);
    }

    public static synchronized String formatCurrency(double amount) {
        return CURRENCY_FORMAT.format(amount);
    }

    public static synchronized String formatDateTime(Date date) {
        if (date == null) return "";
        return DATE_TIME_FORMAT.format(date);
    }

    public static synchronized String formatDate(Date date) {
        if (date == null) return "";
        return DATE_FORMAT.format(date);
    }
}
