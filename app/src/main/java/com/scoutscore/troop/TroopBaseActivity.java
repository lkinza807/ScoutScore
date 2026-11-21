package com.scoutscore.troop;

import android.os.Bundle;
import android.widget.Toast;

import com.scoutscore.R;
import com.scoutscore.auth.AuthNavigator;
import com.scoutscore.auth.SessionManager;
import com.scoutscore.utils.BaseActivity;
import com.scoutscore.utils.Constants;

// Toutes les Activities de l'interface TROOP héritent de cette classe.
// Elles écrivent leur code dans onCreateSecured() et non dans onCreate().
public abstract class TroopBaseActivity extends BaseActivity {

    @Override
    protected final void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (!SessionManager.hasRole(this, Constants.ROLE_TROOP)) {
            Toast.makeText(this, R.string.error_access_denied, Toast.LENGTH_LONG).show();
            AuthNavigator.goToHomeOrLogin(this);
            return;   // onCreateSecured n'est jamais appelée : aucune donnée n'est chargée
        }

        onCreateSecured(savedInstanceState);
    }

    // Appelée seulement si l'utilisateur est bien connecté avec le rôle TROOP
    protected abstract void onCreateSecured(Bundle savedInstanceState);

    // Troupe connectée : TOUJOURS lue dans la session, jamais dans un Intent
    protected int getCurrentTroopId() {
        return SessionManager.getTroopId(this);
    }
}