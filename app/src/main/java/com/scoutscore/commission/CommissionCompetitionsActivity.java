package com.scoutscore.commission;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.scoutscore.R;
import com.scoutscore.models.Competition;
import com.scoutscore.repositories.CompetitionRepository;
import com.scoutscore.utils.DateUtils;
import com.scoutscore.utils.IntentKeys;
import com.scoutscore.utils.LabelHelper;
import com.scoutscore.utils.UiHelper;

import java.util.ArrayList;
import java.util.List;

public class CommissionCompetitionsActivity extends CommissionBaseActivity {

    private boolean ready = false;
    private LinearLayout llList;
    private TextView tvEmpty;

    @Override
    protected void onCreateSecured(Bundle savedInstanceState) {
        setContentView(R.layout.activity_commission_competitions);
        ((TextView) findViewById(R.id.tvHeaderTitle)).setText(R.string.commission_competitions_title);
        llList = findViewById(R.id.llList);
        tvEmpty = findViewById(R.id.tvEmpty);

        findViewById(R.id.btnNewCompetition).setOnClickListener(v ->
                startActivity(new Intent(this, CommissionCompetitionFormActivity.class)));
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
        llList.removeAllViews();
        List<Competition> items = new CompetitionRepository(this).getAll();
        tvEmpty.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);

        LayoutInflater inflater = LayoutInflater.from(this);
        for (Competition c : items) {
            View row = inflater.inflate(R.layout.item_commission_competition, llList, false);

            ((TextView) row.findViewById(R.id.tvCompTitle)).setText(c.getTitle());
            ((TextView) row.findViewById(R.id.tvCompDates)).setText(getString(
                    R.string.commission_competition_dates_format,
                    DateUtils.formatDate(this, c.getStartDate()),
                    DateUtils.formatDate(this, c.getEndDate())));
            UiHelper.styleBadge(this, row.findViewById(R.id.tvCompStatus),
                    LabelHelper.competitionStatus(this, c.getStatus()),
                    UiHelper.competitionStatusColor(this, c.getStatus()));
            ((TextView) row.findViewById(R.id.tvCompFlags)).setText(flagsText(c));

            final int competitionId = c.getId();
            row.setOnClickListener(v -> {
                Intent intent = new Intent(this, CommissionCompetitionDetailActivity.class);
                intent.putExtra(IntentKeys.EXTRA_COMPETITION_ID, competitionId);
                startActivity(intent);
            });
            llList.addView(row);
        }
    }

    // "Inscriptions ouvertes · Dépôts fermés · Classement publié"
    private String flagsText(Competition c) {
        List<String> parts = new ArrayList<>();
        parts.add(getString(c.isRegistrationOpen() ? R.string.commission_flag_registration_open
                : R.string.commission_flag_registration_closed));
        parts.add(getString(c.isSubmissionsOpen() ? R.string.commission_flag_submissions_open
                : R.string.commission_flag_submissions_closed));
        if (c.isRankingPublished()) {
            parts.add(getString(R.string.commission_flag_ranking_published));
        }
        return android.text.TextUtils.join(" · ", parts);
    }
}