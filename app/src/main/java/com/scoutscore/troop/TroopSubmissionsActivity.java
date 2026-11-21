package com.scoutscore.troop;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.scoutscore.R;
import com.scoutscore.models.Competition;
import com.scoutscore.models.SubmissionSummary;
import com.scoutscore.repositories.CompetitionRepository;
import com.scoutscore.repositories.SubmissionRepository;
import com.scoutscore.utils.FormatUtils;
import com.scoutscore.utils.IntentKeys;
import com.scoutscore.utils.LabelHelper;
import com.scoutscore.utils.UiHelper;

import java.util.List;

public class TroopSubmissionsActivity extends TroopTabActivity {

    private LinearLayout llList;
    private TextView tvEmpty;

    @Override
    protected int getLayoutResId() {
        return R.layout.activity_troop_submissions;
    }

    @Override
    protected int getNavItemId() {
        return R.id.nav_submissions;
    }

    @Override
    protected void onTabCreated(Bundle savedInstanceState) {
        ((TextView) findViewById(R.id.tvHeaderTitle)).setText(R.string.troop_submissions_title);
        llList = findViewById(R.id.llList);
        tvEmpty = findViewById(R.id.tvEmpty);
    }

    @Override
    protected void onTabResume() {
        llList.removeAllViews();

        Competition competition = new CompetitionRepository(this).getActiveCompetition();
        List<SubmissionSummary> items = competition == null
                ? new java.util.ArrayList<>()
                : new SubmissionRepository(this)
                .getSummariesByTroop(getCurrentTroopId(), competition.getId(), 0);

        tvEmpty.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);

        LayoutInflater inflater = LayoutInflater.from(this);
        for (SubmissionSummary s : items) {
            View row = inflater.inflate(R.layout.item_troop_history, llList, false);

            ((TextView) row.findViewById(R.id.tvHistoryTitle)).setText(s.getActivityTitle());
            ((TextView) row.findViewById(R.id.tvHistoryDate))
                    .setText(FormatUtils.dateOrDateTime(this, s.getDate()));
            UiHelper.styleBadge(this, row.findViewById(R.id.tvHistoryStatus),
                    LabelHelper.submissionStatus(this, s.getStatus()),
                    LabelHelper.statusColor(this, s.getStatus()));

            TextView tvPoints = row.findViewById(R.id.tvHistoryPoints);
            if (s.getPoints() != null) {
                tvPoints.setText(FormatUtils.points(this, s.getPoints()));
                tvPoints.setVisibility(View.VISIBLE);
            } else {
                tvPoints.setVisibility(View.GONE);
            }

            final int activityId = s.getCompetitionActivityId();
            row.setOnClickListener(v -> {
                Intent intent = new Intent(this, TroopSubmissionFormActivity.class);
                intent.putExtra(IntentKeys.EXTRA_COMPETITION_ACTIVITY_ID, activityId);
                startActivity(intent);
            });
            llList.addView(row);
        }
    }
}