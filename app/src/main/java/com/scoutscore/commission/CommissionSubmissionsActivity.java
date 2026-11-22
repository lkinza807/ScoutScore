package com.scoutscore.commission;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import com.scoutscore.R;
import com.scoutscore.models.Competition;
import com.scoutscore.models.CompetitionActivity;
import com.scoutscore.models.SubmissionSummary;
import com.scoutscore.models.Troop;
import com.scoutscore.repositories.CompetitionRepository;
import com.scoutscore.repositories.SubmissionReviewRepository;
import com.scoutscore.repositories.TroopRepository;
import com.scoutscore.utils.Constants;
import com.scoutscore.utils.FormatUtils;
import com.scoutscore.utils.IntentKeys;
import com.scoutscore.utils.LabelHelper;
import com.scoutscore.utils.UiHelper;

import java.util.ArrayList;
import java.util.List;

public class CommissionSubmissionsActivity extends CommissionTabActivity {

    private Spinner spStatus;
    private Spinner spTroop;
    private Spinner spType;
    private Spinner spActivity;
    private View cardFilters;
    private LinearLayout llList;
    private TextView tvEmpty;

    private Competition competition;
    private boolean filtersReady = false;

    // Valeur associée à chaque ligne des listes déroulantes (null ou 0 = "tous")
    private final List<String> statusCodes = new ArrayList<>();
    private final List<Integer> troopIds = new ArrayList<>();
    private final List<String> typeCodes = new ArrayList<>();
    private final List<Integer> activityIds = new ArrayList<>();

    @Override
    protected int getLayoutResId() {
        return R.layout.activity_commission_submissions;
    }

    @Override
    protected int getNavItemId() {
        return R.id.nav_submissions;
    }

    @Override
    protected void onTabCreated(Bundle savedInstanceState) {
        ((TextView) findViewById(R.id.tvHeaderTitle)).setText(R.string.commission_submissions_title);
        spStatus = findViewById(R.id.spStatus);
        spTroop = findViewById(R.id.spTroop);
        spType = findViewById(R.id.spType);
        spActivity = findViewById(R.id.spActivity);
        cardFilters = findViewById(R.id.cardFilters);
        llList = findViewById(R.id.llList);
        tvEmpty = findViewById(R.id.tvEmpty);

        competition = new CompetitionRepository(this).getActiveCompetition();
        if (competition == null) {
            cardFilters.setVisibility(View.GONE);
            tvEmpty.setText(R.string.commission_submissions_no_competition);
            tvEmpty.setVisibility(View.VISIBLE);
            return;
        }
        setupFilters();
    }

    @Override
    protected void onTabResume() {
        if (competition != null && filtersReady) {
            loadList();
        }
    }

    private void setupFilters() {
        // Statuts
        List<String> labels = new ArrayList<>();
        statusCodes.add(null);
        labels.add(getString(R.string.filter_all_statuses));
        String[] statuses = {Constants.STATUS_SUBMITTED, Constants.STATUS_UNDER_EVALUATION,
                Constants.STATUS_REVISION_REQUESTED, Constants.STATUS_VALIDATED, Constants.STATUS_REJECTED};
        for (String code : statuses) {
            statusCodes.add(code);
            labels.add(LabelHelper.submissionStatus(this, code));
        }
        spStatus.setAdapter(spinnerAdapter(labels));

        // Troupes
        labels = new ArrayList<>();
        troopIds.add(0);
        labels.add(getString(R.string.filter_all_troops));
        for (Troop troop : new TroopRepository(this).getAllActive()) {
            troopIds.add(troop.getId());
            labels.add(troop.getName());
        }
        spTroop.setAdapter(spinnerAdapter(labels));

        // Types
        labels = new ArrayList<>();
        typeCodes.add(null);
        labels.add(getString(R.string.filter_all_types));
        typeCodes.add(Constants.ACTIVITY_MANDATORY);
        labels.add(LabelHelper.activityType(this, Constants.ACTIVITY_MANDATORY));
        typeCodes.add(Constants.ACTIVITY_BONUS);
        labels.add(LabelHelper.activityType(this, Constants.ACTIVITY_BONUS));
        spType.setAdapter(spinnerAdapter(labels));

        // Activités de la compétition
        labels = new ArrayList<>();
        activityIds.add(0);
        labels.add(getString(R.string.filter_all_activities));
        for (CompetitionActivity a : new CompetitionRepository(this).getVisibleActivities(competition.getId())) {
            activityIds.add(a.getId());
            labels.add(a.getTitleSnapshot());
        }
        spActivity.setAdapter(spinnerAdapter(labels));

        // Chaque changement de filtre recharge la liste
        AdapterView.OnItemSelectedListener listener = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (filtersReady) {
                    loadList();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        };
        spStatus.setOnItemSelectedListener(listener);
        spTroop.setOnItemSelectedListener(listener);
        spType.setOnItemSelectedListener(listener);
        spActivity.setOnItemSelectedListener(listener);

        filtersReady = true;
        loadList();
    }

    private ArrayAdapter<String> spinnerAdapter(List<String> labels) {
        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, labels);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        return adapter;
    }

    private void loadList() {
        llList.removeAllViews();

        String status = statusCodes.get(spStatus.getSelectedItemPosition());
        int troopId = troopIds.get(spTroop.getSelectedItemPosition());
        String type = typeCodes.get(spType.getSelectedItemPosition());
        int activityId = activityIds.get(spActivity.getSelectedItemPosition());

        List<SubmissionSummary> items = new SubmissionReviewRepository(this)
                .search(competition.getId(), status, troopId, type, activityId);

        tvEmpty.setText(R.string.commission_submissions_empty);
        tvEmpty.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);

        LayoutInflater inflater = LayoutInflater.from(this);
        for (SubmissionSummary s : items) {
            View row = inflater.inflate(R.layout.item_commission_submission, llList, false);

            ((TextView) row.findViewById(R.id.tvRowTroop)).setText(s.getTroopName());
            ((TextView) row.findViewById(R.id.tvRowActivity)).setText(s.getActivityTitle());
            ((TextView) row.findViewById(R.id.tvRowDate))
                    .setText(FormatUtils.dateOrDateTime(this, s.getDate()));

            UiHelper.styleBadge(this, row.findViewById(R.id.tvRowStatus),
                    LabelHelper.submissionStatus(this, s.getStatus()),
                    LabelHelper.statusColor(this, s.getStatus()));
            UiHelper.styleBadge(this, row.findViewById(R.id.tvRowType),
                    LabelHelper.activityType(this, s.getActivityType()),
                    UiHelper.activityTypeColor(this, s.getActivityType()));

            TextView tvPoints = row.findViewById(R.id.tvRowPoints);
            if (s.getPoints() != null) {
                tvPoints.setText(FormatUtils.points(this, s.getPoints()));
                tvPoints.setVisibility(View.VISIBLE);
            } else {
                tvPoints.setVisibility(View.GONE);
            }

            final int submissionId = s.getSubmissionId();
            row.setOnClickListener(v -> {
                Intent intent = new Intent(this, CommissionReviewActivity.class);
                intent.putExtra(IntentKeys.EXTRA_SUBMISSION_ID, submissionId);
                startActivity(intent);
            });
            llList.addView(row);
        }
    }
}