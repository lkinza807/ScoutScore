package com.scoutscore.troop;

import android.os.Bundle;
import android.widget.TextView;

import com.scoutscore.R;
import com.scoutscore.adapters.RankingListBinder;

// Classement complet vu par une troupe (ouvert depuis l'accueil, sans cinquième onglet)
public class TroopRankingActivity extends TroopBaseActivity {

    private boolean ready = false;

    @Override
    protected void onCreateSecured(Bundle savedInstanceState) {
        setContentView(R.layout.activity_troop_ranking);
        ((TextView) findViewById(R.id.tvHeaderTitle)).setText(R.string.ranking_title);
        ready = true;
    }

    // Recharge à chaque retour : une validation peut avoir changé le classement
    @Override
    protected void onResume() {
        super.onResume();
        if (ready) {
            RankingListBinder.bindScreen(this, getCurrentTroopId());   // sa propre troupe en évidence
        }
    }
}