package com.scoutscore.commission;

import android.os.Bundle;
import android.widget.TextView;

import com.scoutscore.R;
import com.scoutscore.adapters.RankingListBinder;

public class CommissionRankingActivity extends CommissionTabActivity {

    @Override
    protected int getLayoutResId() {
        return R.layout.activity_commission_ranking;
    }

    @Override
    protected int getNavItemId() {
        return R.id.nav_ranking;
    }

    @Override
    protected void onTabCreated(Bundle savedInstanceState) {
        ((TextView) findViewById(R.id.tvHeaderTitle)).setText(R.string.ranking_title);
    }

    @Override
    protected void onTabResume() {
        RankingListBinder.bindScreen(this, -1);   // la commission n'a pas de troupe à mettre en évidence
    }
}