package com.scoutscore.utils;

import android.content.Context;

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
    protected void onResume() {
        super.onResume();
        // Si la langue a changé depuis un autre écran, on recrée celui-ci
        if (!languageAtCreation.equals(LocaleHelper.getSavedLanguage(this))) {
            recreate();
        }
    }
}