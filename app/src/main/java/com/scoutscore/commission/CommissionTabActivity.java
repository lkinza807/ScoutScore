package com.scoutscore.commission;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.OnBackPressedCallback;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.scoutscore.R;

// Base des écrans à onglets de la commission (Accueil, Soumissions, Classement, Gestion, Profil)
public abstract class CommissionTabActivity extends CommissionBaseActivity {

    private boolean ready = false;

    protected abstract int getLayoutResId();

    protected abstract int getNavItemId();

    protected abstract void onTabCreated(Bundle savedInstanceState);

    protected void onTabResume() {
    }

    @Override
    protected final void onCreateSecured(Bundle savedInstanceState) {
        setContentView(getLayoutResId());
        setupBottomNavigation();

        if (getNavItemId() != R.id.nav_home) {
            getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
                @Override
                public void handleOnBackPressed() {
                    openTab(CommissionDashboardActivity.class);
                }
            });
        }

        onTabCreated(savedInstanceState);
        ready = true;
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (ready) {
            onTabResume();
        }
    }

    private void setupBottomNavigation() {
        BottomNavigationView nav = findViewById(R.id.bottomNav);
        nav.setSelectedItemId(getNavItemId());
        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == getNavItemId()) {
                return true;
            }
            if (id == R.id.nav_home) {
                openTab(CommissionDashboardActivity.class);
            } else if (id == R.id.nav_submissions) {
                openTab(CommissionSubmissionsActivity.class);
            } else if (id == R.id.nav_ranking) {
                openTab(CommissionRankingActivity.class);
            } else if (id == R.id.nav_manage) {
                openTab(CommissionManageActivity.class);
            } else if (id == R.id.nav_profile) {
                openTab(CommissionProfileActivity.class);
            }
            return true;
        });
    }

    private void openTab(Class<?> target) {
        Intent intent = new Intent(this, target);
        intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
        startActivity(intent);
        finish();
    }
}