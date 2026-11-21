package com.scoutscore.utils;

import android.content.Context;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

// Toutes les Activities de ScoutScore héritent de cette classe
public abstract class BaseActivity extends AppCompatActivity {

    // Langue utilisée quand cet écran a été créé
    private String languageAtCreation;

    @Override
    protected void attachBaseContext(Context newBase) {
        languageAtCreation = LocaleHelper.getSavedLanguage(newBase);
        super.attachBaseContext(LocaleHelper.applyLocale(newBase));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Impose le sens de lecture selon la langue choisie dans l'application,
        // quel que soit le réglage du téléphone
        int direction = LocaleHelper.isArabic(this)
                ? View.LAYOUT_DIRECTION_RTL
                : View.LAYOUT_DIRECTION_LTR;
        getWindow().getDecorView().setLayoutDirection(direction);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Si la langue a changé depuis un autre écran, on recrée celui-ci
        if (!languageAtCreation.equals(LocaleHelper.getSavedLanguage(this))) {
            recreate();
        }
    }
}