package com.scoutscore.auth;

import android.graphics.Typeface;
import android.os.Bundle;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.content.pm.ApplicationInfo;

import androidx.core.content.ContextCompat;

import com.scoutscore.R;
import com.scoutscore.models.User;
import com.scoutscore.repositories.UserRepository;
import com.scoutscore.utils.BaseActivity;
import com.scoutscore.utils.LocaleHelper;

public class LoginActivity extends BaseActivity {

    private EditText etEmail;
    private EditText etPassword;
    private TextView tvError;
    private TextView tvLangFr;
    private TextView tvLangAr;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Déjà connecté : on va directement à son espace
        if (SessionManager.isLoggedIn(this)) {
            AuthNavigator.goToHome(this, SessionManager.getRole(this));
            return;
        }

        setContentView(R.layout.activity_login);
        // Les comptes de démonstration ne s'affichent que dans une version de développement
        boolean debuggable = (getApplicationInfo().flags & ApplicationInfo.FLAG_DEBUGGABLE) != 0;
        findViewById(R.id.llDemoAccounts).setVisibility(debuggable ? View.VISIBLE : View.GONE);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        tvError = findViewById(R.id.tvError);
        tvLangFr = findViewById(R.id.tvLangFr);
        tvLangAr = findViewById(R.id.tvLangAr);
        CheckBox cbShowPassword = findViewById(R.id.cbShowPassword);
        Button btnLogin = findViewById(R.id.btnLogin);

        setupLanguageSelector();

        cbShowPassword.setOnCheckedChangeListener((button, checked) -> showPassword(checked));
        btnLogin.setOnClickListener(v -> attemptLogin());

        // La touche "OK" du clavier lance aussi la connexion
        etPassword.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                attemptLogin();
                return true;
            }
            return false;
        });
    }

    private void attemptLogin() {

        tvError.setVisibility(View.GONE);

        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();

        if (email.isEmpty() || password.isEmpty()) {
            showError(R.string.login_error_empty);
            return;
        }

        User user = new UserRepository(this).authenticate(email, password);
        if (user == null) {
            showError(R.string.login_error_invalid);
            return;
        }

        SessionManager.saveSession(this, user);
        AuthNavigator.goToHome(this, user.getRole());
    }

    private void showError(int messageRes) {
        tvError.setText(messageRes);
        tvError.setVisibility(View.VISIBLE);
    }

    private void showPassword(boolean show) {
        etPassword.setTransformationMethod(show
                ? HideReturnsTransformationMethod.getInstance()
                : PasswordTransformationMethod.getInstance());
        etPassword.setSelection(etPassword.getText().length());   // garde le curseur à la fin
    }

    // ---------- Sélecteur de langue ----------

    private void setupLanguageSelector() {
        boolean arabic = LocaleHelper.isArabic(this);
        styleLanguageLabel(tvLangFr, !arabic);
        styleLanguageLabel(tvLangAr, arabic);

        tvLangFr.setOnClickListener(v -> changeLanguage(LocaleHelper.LANG_FRENCH));
        tvLangAr.setOnClickListener(v -> changeLanguage(LocaleHelper.LANG_ARABIC));
    }

    // La langue active apparaît en gras et en rouge
    private void styleLanguageLabel(TextView label, boolean active) {
        label.setTypeface(null, active ? Typeface.BOLD : Typeface.NORMAL);
        label.setTextColor(ContextCompat.getColor(this,
                active ? R.color.scout_red : R.color.text_secondary));
    }

    private void changeLanguage(String language) {
        if (language.equals(LocaleHelper.getSavedLanguage(this))) {
            return;
        }
        LocaleHelper.saveLanguage(this, language);
        recreate();
    }
}