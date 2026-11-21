package com.scoutscore.commission;

import android.os.Bundle;
import android.widget.Toast;

import com.scoutscore.R;
import com.scoutscore.auth.AuthNavigator;
import com.scoutscore.auth.SessionManager;
import com.scoutscore.utils.BaseActivity;
import com.scoutscore.utils.Constants;

// Toutes les Activities de l'interface COMMISSION héritent de cette classe.
// Elles écrivent leur code dans onCreateSecured() et non dans onCreate().
public abstract class CommissionBaseActivity extends BaseActivity {

    @Override
    protected final void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (!SessionManager.hasRole(this, Constants.ROLE_COMMISSION)) {
            Toast.makeText(this, R.string.error_access_denied, Toast.LENGTH_LONG).show();
            AuthNavigator.goToHomeOrLogin(this);
            return;
        }

        onCreateSecured(savedInstanceState);
    }

    // Appelée seulement si l'utilisateur est bien connecté avec le rôle COMMISSION
    protected abstract void onCreateSecured(Bundle savedInstanceState);

    // Membre de la commission connecté (utile pour l'évaluateur d'un score)
    protected int getCurrentUserId() {
        return SessionManager.getUserId(this);
    }
}