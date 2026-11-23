package com.scoutscore.commission;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import com.scoutscore.R;

// Onglet Gestion : menu des écrans de gestion
public class CommissionManageActivity extends CommissionTabActivity {

    @Override
    protected int getLayoutResId() {
        return R.layout.activity_commission_manage;
    }

    @Override
    protected int getNavItemId() {
        return R.id.nav_manage;
    }

    @Override
    protected void onTabCreated(Bundle savedInstanceState) {
        ((TextView) findViewById(R.id.tvHeaderTitle)).setText(R.string.commission_manage_title);
        findViewById(R.id.cardManageCompetitions).setOnClickListener(v ->
                startActivity(new Intent(this, CommissionCompetitionsActivity.class)));
        findViewById(R.id.cardManageCatalog).setOnClickListener(v ->
                startActivity(new Intent(this, CommissionCatalogActivity.class)));
    }
}