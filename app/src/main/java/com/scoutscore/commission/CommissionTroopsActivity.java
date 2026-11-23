package com.scoutscore.commission;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;

import com.scoutscore.R;
import com.scoutscore.models.Competition;
import com.scoutscore.models.TroopRegistration;
import com.scoutscore.repositories.CompetitionAdminRepository;
import com.scoutscore.repositories.CompetitionRepository;
import com.scoutscore.utils.IntentKeys;
import com.scoutscore.utils.UiHelper;

import java.util.List;

public class CommissionTroopsActivity extends CommissionBaseActivity {

    private boolean ready = false;
    private int competitionId;
    private LinearLayout llList;
    private TextView tvSummary;
    private TextView tvEmpty;

    @Override
    protected void onCreateSecured(Bundle savedInstanceState) {
        setContentView(R.layout.activity_commission_troops);
        ((TextView) findViewById(R.id.tvHeaderTitle)).setText(R.string.commission_troops_title);
        competitionId = getIntent().getIntExtra(IntentKeys.EXTRA_COMPETITION_ID, -1);
        llList = findViewById(R.id.llList);
        tvSummary = findViewById(R.id.tvSummary);
        tvEmpty = findViewById(R.id.tvEmpty);
        ready = true;
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (ready) {
            load();
        }
    }

    private void load() {
        Competition competition = new CompetitionRepository(this).getById(competitionId);
        if (competition == null) {
            Toast.makeText(this, R.string.error_generic, Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        boolean finalized = competition.isFinalized();

        List<TroopRegistration> items =
                new CompetitionAdminRepository(this).getTroopRegistrations(competitionId);
        tvEmpty.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);

        int registeredCount = 0;
        llList.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);

        for (TroopRegistration t : items) {
            if (t.isRegistered()) {
                registeredCount++;
            }
            View row = inflater.inflate(R.layout.item_commission_troop, llList, false);

            ((TextView) row.findViewById(R.id.tvTroopName)).setText(t.getTroopName());
            ((TextView) row.findViewById(R.id.tvTroopGroup)).setText(t.getGroupName());

            UiHelper.styleBadge(this, row.findViewById(R.id.tvTroopStatus),
                    getString(t.isRegistered() ? R.string.commission_troops_registered
                            : R.string.commission_troops_not_registered),
                    ContextCompat.getColor(this, t.isRegistered()
                            ? R.color.status_validated : R.color.status_draft));

            Button btnToggle = row.findViewById(R.id.btnToggle);
            if (finalized) {
                btnToggle.setVisibility(View.GONE);
            } else {
                btnToggle.setText(t.isRegistered() ? R.string.commission_troops_unregister
                        : R.string.commission_troops_register);
                final int troopId = t.getTroopId();
                final boolean newState = !t.isRegistered();
                btnToggle.setOnClickListener(v -> toggle(troopId, newState));
            }
            llList.addView(row);
        }
        tvSummary.setText(getString(R.string.commission_troops_summary_format,
                registeredCount, items.size()));
    }

    private void toggle(int troopId, boolean register) {
        int result = new CompetitionAdminRepository(this)
                .setTroopRegistered(competitionId, troopId, register);

        if (result == CompetitionAdminRepository.ERR_HAS_SUBMISSIONS) {
            Toast.makeText(this, R.string.commission_troops_error_submissions, Toast.LENGTH_LONG).show();
        } else if (result == CompetitionAdminRepository.ERR_FINALIZED) {
            Toast.makeText(this, R.string.commission_error_finalized, Toast.LENGTH_LONG).show();
        } else if (result != CompetitionAdminRepository.OK) {
            Toast.makeText(this, R.string.error_generic, Toast.LENGTH_LONG).show();
        }
        load();
    }
}