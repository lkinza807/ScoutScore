package com.scoutscore.utils;

import android.content.Context;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class DateUtils {

    // Formats STOCKÉS en base (toujours Locale.US : chiffres 0-9 garantis)
    private static final String DB_DATE = "yyyy-MM-dd";
    private static final String DB_DATE_TIME = "yyyy-MM-dd HH:mm:ss";

    private DateUtils() {
    }

    // Date et heure actuelles, pour submittedAt, createdAt, validatedAt...
    public static String now() {
        return new SimpleDateFormat(DB_DATE_TIME, Locale.US).format(new Date());
    }

    // Date du jour, pour completionDate...
    public static String today() {
        return new SimpleDateFormat(DB_DATE, Locale.US).format(new Date());
    }

    // "2026-11-21" devient "21 novembre 2026" (ou la version arabe)
    public static String formatDate(Context context, String isoDate) {
        if (isoDate == null || isoDate.isEmpty()) {
            return "";
        }
        try {
            Date date = dbDateParser(DB_DATE).parse(isoDate);
            return new SimpleDateFormat("d MMMM yyyy", LocaleHelper.getLocale(context)).format(date);
        } catch (ParseException e) {
            return isoDate;   // format inattendu : on l'affiche tel quel
        }
    }

    // "2026-11-21 14:30:00" devient "21 nov. 2026 14:30"
    public static String formatDateTime(Context context, String isoDateTime) {
        if (isoDateTime == null || isoDateTime.isEmpty()) {
            return "";
        }
        try {
            Date date = dbDateParser(DB_DATE_TIME).parse(isoDateTime);
            return new SimpleDateFormat("d MMM yyyy HH:mm", LocaleHelper.getLocale(context)).format(date);
        } catch (ParseException e) {
            return isoDateTime;
        }
    }

    // La saisie "yyyy-MM-dd" est-elle une vraie date ? (ex. 2026-02-30 est refusée)
    public static boolean isValidDate(String isoDate) {
        if (isoDate == null) {
            return false;
        }
        try {
            dbDateParser(DB_DATE).parse(isoDate);
            return true;
        } catch (ParseException e) {
            return false;
        }
    }

    // La fin est-elle le même jour ou après le début ? (ordre alphabétique = ordre chronologique)
    public static boolean isEndNotBeforeStart(String startDate, String endDate) {
        return startDate != null && endDate != null && endDate.compareTo(startDate) >= 0;
    }

    private static SimpleDateFormat dbDateParser(String pattern) {
        SimpleDateFormat format = new SimpleDateFormat(pattern, Locale.US);
        format.setLenient(false);   // refuse les dates impossibles
        return format;
    }
}