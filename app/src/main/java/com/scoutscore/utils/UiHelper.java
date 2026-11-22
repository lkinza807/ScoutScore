package com.scoutscore.utils;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.scoutscore.R;

public final class UiHelper {

    private UiHelper() {
    }

    // Transforme un TextView en pastille colorée avec un texte
    public static void styleBadge(Context context, TextView view, String text, int color) {
        view.setText(text);
        Drawable background = ContextCompat.getDrawable(context, R.drawable.bg_badge).mutate();
        background.setTint(color);
        view.setBackground(background);
    }

    public static int competitionStatusColor(Context context, String status) {
        int colorRes;
        if (Constants.COMPETITION_ACTIVE.equals(status)) {
            colorRes = R.color.status_validated;
        } else if (Constants.COMPETITION_FINALIZED.equals(status)) {
            colorRes = R.color.scout_brown;
        } else {
            colorRes = R.color.status_draft;
        }
        return ContextCompat.getColor(context, colorRes);
    }

    public static int activityTypeColor(Context context, String type) {
        int colorRes = Constants.ACTIVITY_BONUS.equals(type)
                ? R.color.scout_brown
                : R.color.scout_red_dark;
        return ContextCompat.getColor(context, colorRes);
    }

    // La langue active apparaît en gras et en rouge
    public static void styleLanguageLabel(Context context, TextView label, boolean active) {
        label.setTypeface(null, active ? Typeface.BOLD : Typeface.NORMAL);
        label.setTextColor(ContextCompat.getColor(context,
                active ? R.color.scout_red : R.color.text_secondary));
    }
    // Pastille ronde de position : or, argent, bronze pour le podium, grise sinon
    public static void styleRankBadge(Context context, TextView view, int position, boolean podium) {
        int colorRes;
        if (podium) {
            colorRes = position == 1 ? R.color.rank_gold
                    : position == 2 ? R.color.rank_silver : R.color.rank_bronze;
        } else {
            colorRes = R.color.divider;
        }
        view.setText(String.valueOf(position));
        Drawable background = ContextCompat.getDrawable(context, R.drawable.bg_circle).mutate();
        background.setTint(ContextCompat.getColor(context, colorRes));
        view.setBackground(background);
    }
}