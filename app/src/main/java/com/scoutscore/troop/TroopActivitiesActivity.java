package com.scoutscore.troop;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.content.Intent;
import com.scoutscore.utils.IntentKeys;

import androidx.core.content.ContextCompat;

import com.scoutscore.R;
import com.scoutscore.models.Competition;
import com.scoutscore.models.CompetitionActivity;
import com.scoutscore.repositories.CompetitionRepository;
import com.scoutscore.repositories.SubmissionRepository;
import com.scoutscore.utils.FormatUtils;
import com.scoutscore.utils.LabelHelper;
import com.scoutscore.utils.UiHelper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TroopActivitiesActivity extends TroopTabActivity {

    private LinearLayout llMandatory;
    private LinearLayout llBonus;
    private View sectionMandatory;
    private View sectionBonus;
    private TextView tvEmpty;

    @Override
    protected int getLayoutResId() {
        return R.layout.activity_troop_activities;
    }

    @Override
    protected int getNavItemId() {
        return R.id.nav_activities;
    }

    @Override
    protected void onTabCreated(Bundle savedInstanceState) {
        ((TextView) findViewById(R.id.tvHeaderTitle)).setText(R.string.troop_activities_title);
        llMandatory = findViewById(R.id.llMandatory);
        llBonus = findViewById(R.id.llBonus);
        sectionMandatory = findViewById(R.id.sectionMandatory);
        sectionBonus = findViewById(R.id.sectionBonus);
        tvEmpty = findViewById(R.id.tvEmpty);
    }

    @Override
    protected void onTabResume() {
        loadData();
    }

    private void loadData() {
        llMandatory.removeAllViews();
        llBonus.removeAllViews();

        Competition competition = new CompetitionRepository(this).getActiveCompetition();
        List<CompetitionActivity> activities = new ArrayList<>();
        Map<Integer, String> statuses = new HashMap<>();
        if (competition != null) {
            activities = new CompetitionRepository(this).getVisibleActivities(competition.getId());
            statuses = new SubmissionRepository(this)
                    .getStatusByActivity(getCurrentTroopId(), competition.getId());
        }

        LayoutInflater inflater = LayoutInflater.from(this);
        int mandatoryCount = 0;
        int bonusCount = 0;

        for (CompetitionActivity a : activities) {
            View card = inflater.inflate(R.layout.item_troop_activity, llMandatory, false);
            bindActivityCard(card, a, statuses.get(a.getId()));
            final int competitionActivityId = a.getId();
            card.setOnClickListener(v -> {
                Intent intent = new Intent(this, TroopActivityDetailActivity.class);
                intent.putExtra(IntentKeys.EXTRA_COMPETITION_ACTIVITY_ID, competitionActivityId);
                startActivity(intent);
            });
            if (a.isBonus()) {
                llBonus.addView(card);
                bonusCount++;
            } else {
                llMandatory.addView(card);
                mandatoryCount++;
            }
        }

        sectionMandatory.setVisibility(mandatoryCount > 0 ? View.VISIBLE : View.GONE);
        sectionBonus.setVisibility(bonusCount > 0 ? View.VISIBLE : View.GONE);
        tvEmpty.setVisibility(activities.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void bindActivityCard(View card, CompetitionActivity a, String submissionStatus) {
        ((TextView) card.findViewById(R.id.tvActivityTitle)).setText(a.getTitleSnapshot());
        ((TextView) card.findViewById(R.id.tvActivityCategory)).setText(a.getCategorySnapshot());
        ((TextView) card.findViewById(R.id.tvActivityMax)).setText(getString(
                R.string.troop_activity_max_format,
                FormatUtils.number(this, a.getMaxPointsSnapshot())));

        UiHelper.styleBadge(this, card.findViewById(R.id.tvActivityType),
                LabelHelper.activityType(this, a.getActivityType()),
                UiHelper.activityTypeColor(this, a.getActivityType()));

        if (submissionStatus == null) {
            UiHelper.styleBadge(this, card.findViewById(R.id.tvActivityStatus),
                    getString(R.string.participation_not_started),
                    ContextCompat.getColor(this, R.color.status_draft));
        } else {
            UiHelper.styleBadge(this, card.findViewById(R.id.tvActivityStatus),
                    LabelHelper.submissionStatus(this, submissionStatus),
                    LabelHelper.statusColor(this, submissionStatus));
        }
    }
}