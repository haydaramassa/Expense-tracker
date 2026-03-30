package com.example.expense_tracker.ui;

import java.text.DecimalFormat;

public class MoneyFormatter {

    private static final DecimalFormat FORMAT = new DecimalFormat("#,##0.00");

    public static String format(Double amount) {
        if (amount == null) {
            return "$0.00";
        }
        return "$" + FORMAT.format(amount);
    }
}