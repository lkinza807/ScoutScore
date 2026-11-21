package com.scoutscore.auth;

import android.os.Bundle;
import android.widget.Button;

import com.scoutscore.R;
import com.scoutscore.models.User;
import com.scoutscore.utils.BaseActivity;
import com.scoutscore.utils.Constants;
import com.scoutscore.utils.LocaleHelper;

public class LoginActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Déjà connecté : on va directement à son espace
        if (SessionManager.isLoggedIn(this)) {
            AuthNavigator.goToHome(this, SessionManager.getRole(this));
            return;
        }

        setContentView(R.layout.activity_login);

        Button btnFrench = findViewById(R.id.btnFrench);
        Button btnArabic = findViewById(R.id.btnArabic);
        Button btnTestTroop = findViewById(R.id.btnTestTroop);
        Button btnTestCommission = findViewById(R.id.btnTestCommission);

        btnFrench.setOnClickListener(v -> changeLanguage(LocaleHelper.LANG_FRENCH));
        btnArabic.setOnClickListener(v -> changeLanguage(LocaleHelper.LANG_ARABIC));

        btnTestTroop.setOnClickListener(v -> loginAsTest(Constants.ROLE_TROOP));
        btnTestCommission.setOnClickListener(v -> loginAsTest(Constants.ROLE_COMMISSION));
    }

    // PROVISOIRE : simule une connexion sans base de données ni mot de passe.
    // Sera remplacée en Phase 2 par une vérification réelle (UserRepository + PasswordHasher).
    private void loginAsTest(String role) {
        User user = new User();
        user.setId(1);
        user.setEmail("test@scoutscore.tn");
        user.setRole(role);
        user.setActive(true);
        if (Constants.ROLE_TROOP.equals(role)) {
            user.setTroopId(1);   // identifiant fictif : aucune requête ne l'utilise encore
        }

        SessionManager.saveSession(this, user);
        AuthNavigator.goToHome(this, role);
    }

    private void changeLanguage(String language) {
        if (language.equals(LocaleHelper.getSavedLanguage(this))) {
            return;
        }
        LocaleHelper.saveLanguage(this, language);
        recreate();
    }
}