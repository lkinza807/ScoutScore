package com.scoutscore.utils;

// Le calcul des notes, écrit UNE seule fois : l'écran l'utilise pour l'affichage immédiat,
// le repository pour la note officielle. Les deux ne peuvent donc jamais diverger.
public final class ScoreCalculator {

    private ScoreCalculator() {
    }

    // Arrondit à 2 décimales (évite 0.6000000000000001)
    public static double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    // Pourcentage d'un niveau, ou -1 si le niveau est inconnu
    public static double percentageForLevel(String level, double bien, double moyen, double mediocre) {
        if (Constants.LEVEL_BIEN.equals(level)) {
            return bien;
        }
        if (Constants.LEVEL_MOYEN.equals(level)) {
            return moyen;
        }
        if (Constants.LEVEL_MEDIOCRE.equals(level)) {
            return mediocre;
        }
        return -1;
    }

    // Points d'un niveau : maximum du critère x pourcentage / 100
    public static double levelPoints(double criterionMax, double percentage) {
        return round2(criterionMax * percentage / 100.0);
    }

    // Une note manuelle doit être comprise entre 0 et le maximum du critère
    public static boolean isValidManual(double value, double criterionMax) {
        return value >= 0 && value <= criterionMax;
    }

    // Le total d'une activité ne dépasse jamais son maximum
    public static double clampTotal(double total, double activityMax) {
        return round2(Math.min(total, activityMax));
    }
}