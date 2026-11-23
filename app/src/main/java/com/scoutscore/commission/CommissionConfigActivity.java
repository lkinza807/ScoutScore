package com.scoutscore.commission;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.scoutscore.R;
import com.scoutscore.models.ActivityCatalog;
import com.scoutscore.models.Competition;
import com.scoutscore.models.CompetitionActivity;
import com.scoutscore.repositories.CatalogRepository;
import com.scoutscore.repositories.CompetitionConfigRepository;
import com.scoutscore.repositories.CompetitionRepository;
import com.scoutscore.utils.Constants;
import com.scoutscore.utils.FormatUtils;
import com.scoutscore.utils.IntentKeys;
import com.scoutscore.utils.LabelHelper;
import com.scoutscore.utils.UiHelper;

import java.util.List;

// Activités d'une compétition : ajout depuis le catalogue (copie figée), type, visibilité, retrait
public class CommissionConfigActivity extends CommissionBaseActivity {

    private boolean ready = false;
    private int competitionId;

    private TextView tvCompetition;
    private TextView tvNote;
    private View btnAdd;
    private TextView tvEmpty;
    private LinearLayout llList;

    @Override
    protected void onCreateSecured(Bundle savedInstanceState) {
        setContentView(R.layout.activity_commission_config);
        ((TextView) findViewById(R.id.tvHeaderTitle)).setText(R.string.commission_config_title);
        competitionId = getIntent().getIntExtra(IntentKeys.EXTRA_COMPETITION_ID, -1);

        tvCompetition = findViewById(R.id.tvConfigCompetition);
        tvNote = findViewById(R.id.tvConfigNote);
        btnAdd = findViewById(R.id.btnAddActivity);
        tvEmpty = findViewById(R.id.tvEmpty);
        llList = findViewById(R.id.llList);

        btnAdd.setOnClickListener(v -> showAddDialog());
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

        tvCompetition.setText(competition.getTitle());
        tvNote.setVisibility(finalized ? View.VISIBLE : View.GONE);
        btnAdd.setVisibility(finalized ? View.GONE : View.VISIBLE);

        List<CompetitionActivity> items =
                new CompetitionRepository(this).getAllActivities(competitionId);
        tvEmpty.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);

        llList.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);
        for (CompetitionActivity a : items) {
            View row = inflater.inflate(R.layout.item_commission_config_activity, llList, false);

            ((TextView) row.findViewById(R.id.tvCfgTitle)).setText(a.getTitleSnapshot());
            ((TextView) row.findViewById(R.id.tvCfgCategory)).setText(a.getCategorySnapshot());
            ((TextView) row.findViewById(R.id.tvCfgMax)).setText(getString(
                    R.string.troop_activity_max_format,
                    FormatUtils.number(this, a.getMaxPointsSnapshot())));
            UiHelper.styleBadge(this, row.findViewById(R.id.tvCfgType),
                    LabelHelper.activityType(this, a.getActivityType()),
                    UiHelper.activityTypeColor(this, a.getActivityType()));
            UiHelper.styleBadge(this, row.findViewById(R.id.tvCfgVisible),
                    getString(a.isVisibleToTroops() ? R.string.comp_activity_active
                            : R.string.comp_activity_inactive),
                    androidx.core.content.ContextCompat.getColor(this, a.isVisibleToTroops()
                            ? R.color.status_validated : R.color.status_draft));

            if (!finalized) {
                row.setOnClickListener(v -> showActionsDialog(a));   // consultation seule si finalisée
            } else {
                row.setClickable(false);
            }
            llList.addView(row);
        }
    }

    // ---------- Ajout depuis le catalogue ----------

    private void showAddDialog() {
        List<ActivityCatalog> available = new CatalogRepository(this).getAvailableToAdd(competitionId);
        if (available.isEmpty()) {
            Toast.makeText(this, R.string.commission_config_none_available, Toast.LENGTH_LONG).show();
            return;
        }
        String[] titles = new String[available.size()];
        for (int i = 0; i < titles.length; i++) {
            titles[i] = available.get(i).getTitle();
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.commission_config_pick_activity)
                .setItems(titles, (dialog, which) -> showTypeDialog(available.get(which).getId()))
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    private void showTypeDialog(int activityId) {
        String[] types = {
                LabelHelper.activityType(this, Constants.ACTIVITY_MANDATORY),
                LabelHelper.activityType(this, Constants.ACTIVITY_BONUS)};
        new AlertDialog.Builder(this)
                .setTitle(R.string.commission_config_pick_type)
                .setItems(types, (dialog, which) -> handleResult(
                        new CompetitionConfigRepository(this).addActivity(competitionId, activityId,
                                which == 0 ? Constants.ACTIVITY_MANDATORY : Constants.ACTIVITY_BONUS),
                        R.string.commission_config_toast_added))
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    // ---------- Actions sur une activité ----------

    private void showActionsDialog(CompetitionActivity a) {
        String[] actions = {
                getString(a.isBonus() ? R.string.commission_config_make_mandatory
                        : R.string.commission_config_make_bonus),
                getString(a.isVisibleToTroops() ? R.string.commission_config_hide
                        : R.string.commission_config_show),
                getString(R.string.commission_config_remove)};

        new AlertDialog.Builder(this)
                .setTitle(a.getTitleSnapshot())
                .setItems(actions, (dialog, which) -> {
                    CompetitionConfigRepository repository = new CompetitionConfigRepository(this);
                    if (which == 0) {
                        handleResult(repository.setType(a.getId(), a.isBonus()
                                        ? Constants.ACTIVITY_MANDATORY : Constants.ACTIVITY_BONUS),
                                R.string.commission_config_toast_updated);
                    } else if (which == 1) {
                        handleResult(repository.setVisible(a.getId(), !a.isVisibleToTroops()),
                                R.string.commission_config_toast_updated);
                    } else {
                        confirmRemove(a);
                    }
                })
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    private void confirmRemove(CompetitionActivity a) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.commission_config_confirm_remove_title)
                .setMessage(R.string.commission_config_confirm_remove_message)
                .setPositiveButton(R.string.action_confirm, (d, w) -> handleResult(
                        new CompetitionConfigRepository(this).remove(a.getId()),
                        R.string.commission_config_toast_updated))
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    private void handleResult(int result, int successMessageRes) {
        int messageRes;
        switch (result) {
            case CompetitionConfigRepository.OK:
                messageRes = successMessageRes;
                break;
            case CompetitionConfigRepository.ERR_FINALIZED:
                messageRes = R.string.commission_error_finalized;
                break;
            case CompetitionConfigRepository.ERR_DUPLICATE:
                messageRes = R.string.commission_config_error_duplicate;
                break;
            case CompetitionConfigRepository.ERR_HAS_SUBMISSIONS:
                messageRes = R.string.commission_config_error_submissions;
                break;
            default:
                messageRes = R.string.error_generic;
                break;
        }
        Toast.makeText(this, messageRes, Toast.LENGTH_LONG).show();
        load();
    }
}