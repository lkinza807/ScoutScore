package com.scoutscore.auth;

import android.app.Activity;
import android.content.Intent;

import com.scoutscore.commission.CommissionDashboardActivity;
import com.scoutscore.troop.TroopDashboardActivity;
import com.scoutscore.utils.Constants;

// Décide vers quel écran envoyer l'utilisateur
public final class AuthNavigator {

    private AuthNavigator() {
    }

    // Vers la connexion, en effaçant l'historique des écrans
    public static void goToLogin(Activity activity) {
        openAndClearHistory(activity, LoginActivity.class);
    }

    // Vers l'accueil correspondant au rôle
    public static void goToHome(Activity activity, String role) {
        if (Constants.ROLE_TROOP.equals(role)) {
            openAndClearHistory(activity, TroopDashboardActivity.class);
        } else if (Constants.ROLE_COMMISSION.equals(role)) {
            openAndClearHistory(activity, CommissionDashboardActivity.class);
        } else {
            // Rôle inconnu : par sécurité, on repart de zéro
            SessionManager.logout(activity);
            goToLogin(activity);
        }
    }

    // Connecté : son propre accueil. Sinon : la connexion.
    public static void goToHomeOrLogin(Activity activity) {
        if (SessionManager.isLoggedIn(activity)) {
            goToHome(activity, SessionManager.getRole(activity));
        } else {
            goToLogin(activity);
        }
    }

    public static void logout(Activity activity) {
        SessionManager.logout(activity);
        goToLogin(activity);
    }

    private static void openAndClearHistory(Activity activity, Class<?> target) {
        Intent intent = new Intent(activity, target);
        // NEW_TASK + CLEAR_TASK : le bouton Retour ne ramène pas aux anciens écrans
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(intent);
        activity.finish();
    }
}