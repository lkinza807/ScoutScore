package com.scoutscore.auth;

import android.content.Context;
import android.content.SharedPreferences;

import com.scoutscore.models.User;

// Mémorise la personne connectée (dans un fichier de préférences distinct de la langue)
public final class SessionManager {

    private static final String PREFS_NAME = "scoutscore_session";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_ROLE = "role";
    private static final String KEY_TROOP_ID = "troop_id";

    private SessionManager() {
    }

    // À appeler une seule fois, après une connexion réussie
    public static void saveSession(Context context, User user) {
        Integer troopId = user.getTroopId();
        prefs(context).edit()
                .putInt(KEY_USER_ID, user.getId())
                .putString(KEY_ROLE, user.getRole())
                .putInt(KEY_TROOP_ID, troopId == null ? -1 : troopId)
                .apply();
    }

    public static int getUserId(Context context) {
        return prefs(context).getInt(KEY_USER_ID, -1);       // -1 : personne n'est connecté
    }

    public static String getRole(Context context) {
        return prefs(context).getString(KEY_ROLE, null);
    }

    public static int getTroopId(Context context) {
        return prefs(context).getInt(KEY_TROOP_ID, -1);     // -1 pour la commission
    }

    public static boolean isLoggedIn(Context context) {
        return getUserId(context) != -1 && getRole(context) != null;
    }

    // La personne est-elle connectée AVEC ce rôle précis ?
    public static boolean hasRole(Context context, String role) {
        return isLoggedIn(context) && role.equals(getRole(context));
    }

    // Efface la session, mais PAS la langue (autre fichier de préférences)
    public static void logout(Context context) {
        prefs(context).edit().clear().apply();
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }
}