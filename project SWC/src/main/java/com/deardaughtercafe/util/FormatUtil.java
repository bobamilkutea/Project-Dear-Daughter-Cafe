package com.deardaughtercafe.util;

import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class FormatUtil {
    private static final DecimalFormat MONEY = new DecimalFormat("#,##0.00");
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("hh:mm a");
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd/MM/yyyy hh:mm a");

    private FormatUtil() {
    }

    public static String money(Number amount) {
        if (amount == null) {
            return "RM 0.00";
        }
        return "RM " + MONEY.format(amount);
    }

    public static String moneyPlain(Number amount) {
        if (amount == null) {
            return "0.00";
        }
        return MONEY.format(amount);
    }

    public static String date(LocalDateTime value) {
        return value == null ? "" : DATE.format(value);
    }

    public static String time(LocalDateTime value) {
        return value == null ? "" : TIME.format(value);
    }

    public static String dateTime(LocalDateTime value) {
        return value == null ? "" : DATE_TIME.format(value);
    }

    public static String transactionNumber(int id) {
        return String.format("TXN%05d", id);
    }
}
