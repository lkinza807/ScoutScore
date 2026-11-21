package com.scoutscore.troop;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import com.scoutscore.R;
import com.scoutscore.auth.AuthNavigator;
import com.scoutscore.auth.SessionManager;
import com.scoutscore.models.Troop;
import com.scoutscore.models.User;
import com.scoutscore.repositories.TroopRepository;
import com.scoutscore.repositories.UserRepository;
import com.scoutscore.utils.LabelHelper;
import com.scoutscore.utils.LocaleHelper;
import com.scoutscore.utils.UiHelper;

public class TroopProfileActivity extends TroopTabActivity {

    @Override
    protected int getLayoutResId() {
        return R.layout.activity_troop_profile;
    }

    @Override
    protected int getNavItemId() {
        return R.id.nav_profile;
    }

    @Override
    protected void onTabCreated(Bundle savedInstanceState) {
        ((TextView) findViewById(R.id.tvHeaderTitle)).setText(R.string.troop_profile_title);

        Troop troop = new TroopRepository(this).getById(getCurrentTroopId());
        User user = new UserRepository(this).getById(SessionManager.getUserId(this));

        ((TextView) findViewById(R.id.tvProfileTroop))
                .setText(troop == null ? "-" : troop.getName());
        ((TextView) findViewById(R.id.tvProfileGroup))
                .setText(troop == null ? "-" : valueOrDash(troop.getGroupName()));
        ((TextView) findViewById(R.id.tvProfileResponsible))
                .setText(troop == null ? "-" : valueOrDash(troop.getResponsibleName()));
        ((TextView) findViewById(R.id.tvProfileContact))
                .setText(troop == null ? "-" : valueOrDash(troop.getContact()));
        ((TextView) findViewById(R.id.tvProfileAccount)).setText(user == null ? "-"
                : user.getEmail() + "\n" + LabelHelper.role(this, user.getRole()));

        setupLanguageSelector();

        Button btnLogout = findViewById(R.id.btnLogout);
        btnLogout.setOnClickListener(v -> AuthNavigator.logout(this));
    }

    private String valueOrDash(String value) {
        return (value == null || value.isEmpty()) ? "-" : value;
    }

    private void setupLanguageSelector() {
        TextView tvLangFr = findViewById(R.id.tvLangFr);
        TextView tvLangAr = findViewById(R.id.tvLangAr);
        boolean arabic = LocaleHelper.isArabic(this);
        UiHelper.styleLanguageLabel(this, tvLangFr, !arabic);
        UiHelper.styleLanguageLabel(this, tvLangAr, arabic);

        tvLangFr.setOnClickListener(v -> changeLanguage(LocaleHelper.LANG_FRENCH));
        tvLangAr.setOnClickListener(v -> changeLanguage(LocaleHelper.LANG_ARABIC));
    }

    private void changeLanguage(String language) {
        if (language.equals(LocaleHelper.getSavedLanguage(this))) {
            return;
        }
        LocaleHelper.saveLanguage(this, language);
        recreate();   // la base SQLite n'est pas touchée
    }
}