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
}