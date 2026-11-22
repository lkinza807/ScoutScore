package com.scoutscore.commission;

import android.os.Bundle;
import android.widget.TextView;

import com.scoutscore.R;
import com.scoutscore.auth.AuthNavigator;
import com.scoutscore.auth.SessionManager;
import com.scoutscore.models.User;
import com.scoutscore.repositories.UserRepository;
import com.scoutscore.utils.LabelHelper;
import com.scoutscore.utils.LocaleHelper;
import com.scoutscore.utils.UiHelper;

public class CommissionProfileActivity extends CommissionTabActivity {

    @Override
    protected int getLayoutResId() {
        return R.layout.activity_commission_profile;
    }

    @Override
    protected int getNavItemId() {
        return R.id.nav_profile;
    }

    @Override
    protected void onTabCreated(Bundle savedInstanceState) {
        ((TextView) findViewById(R.id.tvHeaderTitle)).setText(R.string.commission_profile_title);

        User user = new UserRepository(this).getById(SessionManager.getUserId(this));
        ((TextView) findViewById(R.id.tvProfileAccount)).setText(user == null ? "-"
                : user.getEmail() + "\n" + LabelHelper.role(this, user.getRole()));

        TextView tvLangFr = findViewById(R.id.tvLangFr);
        TextView tvLangAr = findViewById(R.id.tvLangAr);
        boolean arabic = LocaleHelper.isArabic(this);
        UiHelper.styleLanguageLabel(this, tvLangFr, !arabic);
        UiHelper.styleLanguageLabel(this, tvLangAr, arabic);
        tvLangFr.setOnClickListener(v -> changeLanguage(LocaleHelper.LANG_FRENCH));
        tvLangAr.setOnClickListener(v -> changeLanguage(LocaleHelper.LANG_ARABIC));

        findViewById(R.id.btnLogout).setOnClickListener(v -> AuthNavigator.logout(this));
    }

    private void changeLanguage(String language) {
        if (language.equals(LocaleHelper.getSavedLanguage(this))) {
            return;
        }
        LocaleHelper.saveLanguage(this, language);
        recreate();   // la base SQLite n'est pas touchée
    }
}