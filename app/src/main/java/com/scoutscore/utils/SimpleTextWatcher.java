package com.scoutscore.utils;

import android.text.TextWatcher;

// Évite d'écrire les deux méthodes inutiles de TextWatcher : on ne redéfinit que afterTextChanged
public abstract class SimpleTextWatcher implements TextWatcher {

    @Override
    public void beforeTextChanged(CharSequence s, int start, int count, int after) {
    }

    @Override
    public void onTextChanged(CharSequence s, int start, int before, int count) {
    }
}