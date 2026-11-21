package com.scoutscore.troop;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import com.scoutscore.R;
import com.scoutscore.auth.AuthNavigator;
import com.scoutscore.auth.SessionManager;
import com.scoutscore.commission.CommissionDashboardActivity;
import com.scoutscore.utils.LabelHelper;

public class TroopDashboardActivity extends TroopBaseActivity {

    @Override
    protected void onCreateSecured(Bundle savedInstanceState) {
        setContentView(R.layout.activity_placeholder_dashboard);

        TextView tvTitle = findViewById(R.id.tvTitle);
        TextView tvRole = findViewById(R.id.tvRole);
        Button btnTryOther = findViewById(R.id.btnTryOther);
        Button btnLogout = findViewById(R.id.btnLogout);

        tvTitle.setText(R.string.troop_dashboard_title);
        tvRole.setText(getString(R.string.dashboard_role_label,
                LabelHelper.role(this, SessionManager.getRole(this))));
        btnTryOther.setText(R.string.dashboard_try_commission);

        // TEST PROVISOIRE : prouve que la protection refuse l'accès.
        // À supprimer : une activité TROOP n'ouvre jamais une activité COMMISSION.
        btnTryOther.setOnClickListener(v ->
                startActivity(new Intent(this, CommissionDashboardActivity.class)));

        btnLogout.setOnClickListener(v -> AuthNavigator.logout(this));
    }
}