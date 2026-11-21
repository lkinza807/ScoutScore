package com.scoutscore.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;

import java.util.Locale;

public final class LocaleHelper {

    public static final String LANG_FRENCH = "fr";
    public static final String LANG_ARABIC = "ar";

    private static final String PREFS_NAME = "scoutscore_prefs";
    private static final String KEY_LANGUAGE = "app_language";

    private LocaleHelper() {
    }

    // Langue enregistrée ; français par défaut à la première utilisation
    public static String getSavedLanguage(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_LANGUAGE, LANG_FRENCH);
    }

    // Enregistre la langue choisie
    public static void saveLanguage(Context context, String language) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_LANGUAGE, language).apply();
    }

    public static boolean isArabic(Context context) {
        return LANG_ARABIC.equals(getSavedLanguage(context));
    }

    // Locale correspondant à la langue enregistrée (utile pour formater dates et nombres)
    public static Locale getLocale(Context context) {
        if (isArabic(context)) {
            return Locale.forLanguageTag("ar-TN");   // arabe de Tunisie : chiffres 0-9
        }
        return Locale.forLanguageTag("fr");
    }

    // Retourne un Context configuré avec la langue enregistrée (et son sens d'écriture)
    public static Context applyLocale(Context context) {
        Locale locale = getLocale(context);
        Locale.setDefault(locale);

        Configuration config = new Configuration(context.getResources().getConfiguration());
        config.setLocale(locale);
        config.setLayoutDirection(locale);   // RTL pour l'arabe, LTR pour le français

        return context.createConfigurationContext(config);
    }
}