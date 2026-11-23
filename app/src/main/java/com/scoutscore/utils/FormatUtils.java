package com.scoutscore.utils;

import android.content.Context;

import com.scoutscore.R;

import java.text.NumberFormat;

public final class FormatUtils {

    private FormatUtils() {
    }

    // 6.0 devient "6", 0.6 reste "0.6" (selon la langue choisie)
    public static String number(Context context, double value) {
        NumberFormat format = NumberFormat.getNumberInstance(LocaleHelper.getLocale(context));
        format.setMaximumFractionDigits(2);
        format.setMinimumFractionDigits(0);
        return format.format(value);
    }

    // "6 pts" ou "6 نقطة"
    public static String points(Context context, double value) {
        return context.getString(R.string.points_format, number(context, value));
    }

    // Affiche une date seule ("2026-11-21") ou une date avec heure, selon ce qui est stocké
    public static String dateOrDateTime(Context context, String stored) {
        if (stored == null || stored.isEmpty()) {
            return "";
        }
        return stored.length() > 10
                ? DateUtils.formatDateTime(context, stored)
                : DateUtils.formatDate(context, stored);
    }
    // Lit un nombre saisi par l'utilisateur : "4,5", "4.5" ou "٤٫٥". Retourne NaN si illisible.
    public static double parseNumber(String text) {
        if (text == null) {
            return Double.NaN;
        }
        StringBuilder sb = new StringBuilder();
        for (char ch : text.trim().toCharArray()) {
            int digit = Character.digit(ch, 10);   // reconnaît aussi les chiffres arabes
            if (digit >= 0) {
                sb.append(digit);
            } else if (ch == ',' || ch == '.' || ch == '\u066B') {
                sb.append('.');
            } else {
                return Double.NaN;
            }
        }
        if (sb.length() == 0) {
            return Double.NaN;
        }
        try {
            double value = Double.parseDouble(sb.toString());
            return Double.isInfinite(value) ? Double.NaN : value;
        } catch (NumberFormatException e) {
            return Double.NaN;
        }
    }
}