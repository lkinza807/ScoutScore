package com.scoutscore.troop;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.OnBackPressedCallback;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.scoutscore.R;

// Base des 4 écrans à onglets (Accueil, Activités, Dépôts, Profil) :
// elle affiche le layout, branche la navigation inférieure et gère le bouton Retour.
public abstract class TroopTabActivity extends TroopBaseActivity {

    private boolean ready = false;

    protected abstract int getLayoutResId();

    protected abstract int getNavItemId();                      // R.id.nav_home, nav_activities...

    protected abstract void onTabCreated(Bundle savedInstanceState);   // retrouver les vues

    protected void onTabResume() {                              // (re)charger les données
    }

    @Override
    protected final void onCreateSecured(Bundle savedInstanceState) {
        setContentView(getLayoutResId());
        setupBottomNavigation();

        // Retour depuis un onglet autre que l'accueil : on revient à l'accueil
        if (getNavItemId() != R.id.nav_home) {
            getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
                @Override
                public void handleOnBackPressed() {
                    openTab(TroopDashboardActivity.class);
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
        nav.setSelectedItemId(getNavItemId());   // avant le listener : ne déclenche rien
        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == getNavItemId()) {
                return true;
            }
            if (id == R.id.nav_home) {
                openTab(TroopDashboardActivity.class);
            } else if (id == R.id.nav_activities) {
                openTab(TroopActivitiesActivity.class);
            } else if (id == R.id.nav_submissions) {
                openTab(TroopSubmissionsActivity.class);
            } else if (id == R.id.nav_profile) {
                openTab(TroopProfileActivity.class);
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