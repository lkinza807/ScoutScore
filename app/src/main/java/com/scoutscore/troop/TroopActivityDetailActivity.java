package com.scoutscore.troop;

import android.content.Intent;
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
import com.scoutscore.models.CompetitionActivity;
import com.scoutscore.models.CompetitionCriterion;
import com.scoutscore.models.Submission;
import com.scoutscore.repositories.CompetitionRepository;
import com.scoutscore.repositories.SubmissionRepository;
import com.scoutscore.utils.Constants;
import com.scoutscore.utils.FormatUtils;
import com.scoutscore.utils.IntentKeys;
import com.scoutscore.utils.LabelHelper;
import com.scoutscore.utils.UiHelper;

public class TroopActivityDetailActivity extends TroopBaseActivity {

    private boolean ready = false;
    private int competitionActivityId;

    @Override
    protected void onCreateSecured(Bundle savedInstanceState) {
        setContentView(R.layout.activity_troop_activity_detail);
        ((TextView) findViewById(R.id.tvHeaderTitle)).setText(R.string.troop_detail_title);
        competitionActivityId = getIntent().getIntExtra(IntentKeys.EXTRA_COMPETITION_ACTIVITY_ID, -1);
        ready = true;
    }

    // On recharge à chaque retour : le statut change après une soumission
    @Override
    protected void onResume() {
        super.onResume();
        if (ready) {
            bind();
        }
    }

    private void bind() {
        CompetitionRepository repository = new CompetitionRepository(this);
        Competition competition = repository.getActiveCompetition();
        CompetitionActivity activity = repository.getActivityById(competitionActivityId);

        if (competition == null || activity == null
                || activity.getCompetitionId() != competition.getId()
                || !activity.isVisibleToTroops()) {
            Toast.makeText(this, R.string.troop_detail_unavailable, Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        ((TextView) findViewById(R.id.tvDetailTitle)).setText(activity.getTitleSnapshot());
        ((TextView) findViewById(R.id.tvDetailCategory)).setText(activity.getCategorySnapshot());
        ((TextView) findViewById(R.id.tvDetailDescription)).setText(activity.getDescriptionSnapshot());
        ((TextView) findViewById(R.id.tvDetailMax)).setText(getString(
                R.string.troop_activity_max_format,
                FormatUtils.number(this, activity.getMaxPointsSnapshot())));

        UiHelper.styleBadge(this, findViewById(R.id.tvDetailType),
                LabelHelper.activityType(this, activity.getActivityType()),
                UiHelper.activityTypeColor(this, activity.getActivityType()));

        Submission submission = new SubmissionRepository(this)
                .getByTroopAndActivity(getCurrentTroopId(), activity.getId());

        TextView tvStatus = findViewById(R.id.tvDetailStatus);
        if (submission == null) {
            UiHelper.styleBadge(this, tvStatus, getString(R.string.participation_not_started),
                    ContextCompat.getColor(this, R.color.status_draft));
        } else {
            UiHelper.styleBadge(this, tvStatus,
                    LabelHelper.submissionStatus(this, submission.getStatus()),
                    LabelHelper.statusColor(this, submission.getStatus()));
        }

        fillCriteria(repository, activity);
        setupActionButton(competition, activity, submission);
    }

    private void fillCriteria(CompetitionRepository repository, CompetitionActivity activity) {
        LinearLayout container = findViewById(R.id.llCriteria);
        container.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);

        for (CompetitionCriterion criterion : repository.getCriteria(activity.getId())) {
            View row = inflater.inflate(R.layout.item_criterion, container, false);
            ((TextView) row.findViewById(R.id.tvCriterionName)).setText(criterion.getName());
            ((TextView) row.findViewById(R.id.tvCriterionMax))
                    .setText(FormatUtils.points(this, criterion.getMaxPoints()));
            ((TextView) row.findViewById(R.id.tvCriterionScale)).setText(getString(
                    R.string.criterion_scale_format,
                    FormatUtils.number(this, criterion.getBienPoints()),
                    FormatUtils.number(this, criterion.getMoyenPoints()),
                    FormatUtils.number(this, criterion.getMediocrePoints())));
            container.addView(row);
        }
    }

    private void setupActionButton(Competition competition, CompetitionActivity activity,
                                   Submission submission) {
        Button btnAction = findViewById(R.id.btnAction);

        int labelRes;
        if (submission == null) {
            labelRes = R.string.troop_detail_action_start;
        } else if (submission.isDraft()) {
            labelRes = R.string.troop_detail_action_continue;
        } else if (Constants.STATUS_REVISION_REQUESTED.equals(submission.getStatus())) {
            labelRes = R.string.troop_detail_action_revise;
        } else {
            labelRes = R.string.troop_detail_action_view;
        }
        btnAction.setText(labelRes);

        // Dépôts fermés et rien de commencé : rien à faire sur cet écran
        boolean hidden = submission == null && !competition.isSubmissionsOpen();
        btnAction.setVisibility(hidden ? View.GONE : View.VISIBLE);

        final int activityId = activity.getId();
        btnAction.setOnClickListener(v -> {
            Intent intent = new Intent(this, TroopSubmissionFormActivity.class);
            intent.putExtra(IntentKeys.EXTRA_COMPETITION_ACTIVITY_ID, activityId);
            startActivity(intent);
        });
    }
}