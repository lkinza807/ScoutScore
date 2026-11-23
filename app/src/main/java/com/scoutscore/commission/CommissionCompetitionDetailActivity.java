package com.scoutscore.commission;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.SwitchCompat;

import com.scoutscore.R;
import com.scoutscore.models.Competition;
import com.scoutscore.repositories.CompetitionAdminRepository;
import com.scoutscore.repositories.CompetitionRepository;
import com.scoutscore.utils.DateUtils;
import com.scoutscore.utils.IntentKeys;
import com.scoutscore.utils.LabelHelper;
import com.scoutscore.utils.UiHelper;

public class CommissionCompetitionDetailActivity extends CommissionBaseActivity {

    private boolean ready = false;
    private int competitionId;

    private SwitchCompat swRegistration;
    private SwitchCompat swSubmissions;
    private Button btnEdit;
    private Button btnActivate;
    private Button btnFinalize;
    private Button btnPublish;
    private TextView tvNote;

    @Override
    protected void onCreateSecured(Bundle savedInstanceState) {
        setContentView(R.layout.activity_commission_competition_detail);
        ((TextView) findViewById(R.id.tvHeaderTitle)).setText(R.string.commission_detail_title);
        competitionId = getIntent().getIntExtra(IntentKeys.EXTRA_COMPETITION_ID, -1);

        swRegistration = findViewById(R.id.swRegistration);
        swSubmissions = findViewById(R.id.swSubmissions);
        btnEdit = findViewById(R.id.btnEdit);
        btnActivate = findViewById(R.id.btnActivate);
        btnFinalize = findViewById(R.id.btnFinalize);
        btnPublish = findViewById(R.id.btnPublish);
        tvNote = findViewById(R.id.tvDetailNote);
        ready = true;
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (ready) {
            bind();
        }
    }

    private void bind() {
        Competition c = new CompetitionRepository(this).getById(competitionId);
        if (c == null) {
            Toast.makeText(this, R.string.error_generic, Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        boolean finalized = c.isFinalized();
        boolean active = c.isActive();
        boolean published = c.isRankingPublished();

        ((TextView) findViewById(R.id.tvDetailTitle)).setText(c.getTitle());
        ((TextView) findViewById(R.id.tvDetailYear))
                .setText(getString(R.string.commission_detail_year_format, c.getYear()));
        ((TextView) findViewById(R.id.tvDetailDates)).setText(getString(
                R.string.commission_competition_dates_format,
                DateUtils.formatDate(this, c.getStartDate()),
                DateUtils.formatDate(this, c.getEndDate())));
        UiHelper.styleBadge(this, findViewById(R.id.tvDetailStatus),
                LabelHelper.competitionStatus(this, c.getStatus()),
                UiHelper.competitionStatusColor(this, c.getStatus()));

        // Interrupteurs : modifiables tant que l'édition n'est pas finalisée
        bindSwitch(swRegistration, c.isRegistrationOpen(), !finalized, (b, checked) ->
                handleResult(new CompetitionAdminRepository(this)
                        .setRegistrationOpen(competitionId, checked), R.string.commission_toast_updated));
        bindSwitch(swSubmissions, c.isSubmissionsOpen(), !finalized, (b, checked) ->
                handleResult(new CompetitionAdminRepository(this)
                        .setSubmissionsOpen(competitionId, checked), R.string.commission_toast_updated));

        // Boutons selon l'état de la compétition
        btnEdit.setVisibility(finalized ? View.GONE : View.VISIBLE);
        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(this, CommissionCompetitionFormActivity.class);
            intent.putExtra(IntentKeys.EXTRA_COMPETITION_ID, competitionId);
            startActivity(intent);
        });

        findViewById(R.id.btnTroops).setOnClickListener(v -> {
            Intent intent = new Intent(this, CommissionTroopsActivity.class);
            intent.putExtra(IntentKeys.EXTRA_COMPETITION_ID, competitionId);
            startActivity(intent);
        });
        findViewById(R.id.btnConfig).setOnClickListener(v -> {
            Intent intent = new Intent(this, CommissionConfigActivity.class);
            intent.putExtra(IntentKeys.EXTRA_COMPETITION_ID, competitionId);
            startActivity(intent);
        });

        btnActivate.setVisibility(finalized ? View.GONE : View.VISIBLE);
        btnActivate.setText(active ? R.string.commission_detail_deactivate
                : R.string.commission_detail_activate);
        btnActivate.setOnClickListener(v -> {
            CompetitionAdminRepository repository = new CompetitionAdminRepository(this);
            if (active) {
                handleResult(repository.deactivate(competitionId), R.string.commission_toast_deactivated);
            } else {
                handleResult(repository.activate(competitionId), R.string.commission_toast_activated);
            }
        });

        btnFinalize.setVisibility(active ? View.VISIBLE : View.GONE);
        btnFinalize.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle(R.string.commission_confirm_finalize_title)
                .setMessage(R.string.commission_confirm_finalize_message)
                .setPositiveButton(R.string.action_confirm, (d, w) -> handleResult(
                        new CompetitionAdminRepository(this)
                                .finalizeCompetition(competitionId, getCurrentUserId()),
                        R.string.commission_toast_finalized))
                .setNegativeButton(R.string.action_cancel, null)
                .show());

        btnPublish.setVisibility(finalized && !published ? View.VISIBLE : View.GONE);
        btnPublish.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle(R.string.commission_confirm_publish_title)
                .setMessage(R.string.commission_confirm_publish_message)
                .setPositiveButton(R.string.action_confirm, (d, w) -> handleResult(
                        new CompetitionAdminRepository(this)
                                .publishRanking(competitionId, getCurrentUserId()),
                        R.string.commission_toast_published))
                .setNegativeButton(R.string.action_cancel, null)
                .show());

        if (finalized) {
            tvNote.setText(published ? R.string.commission_detail_published_note
                    : R.string.commission_detail_finalized_note);
            tvNote.setVisibility(View.VISIBLE);
        } else {
            tvNote.setVisibility(View.GONE);
        }
    }

    // Met l'interrupteur à jour SANS déclencher son écouteur
    private void bindSwitch(SwitchCompat sw, boolean checked, boolean enabled,
                            CompoundButton.OnCheckedChangeListener listener) {
        sw.setOnCheckedChangeListener(null);
        sw.setChecked(checked);
        sw.setEnabled(enabled);
        sw.setOnCheckedChangeListener(listener);
    }

    private void handleResult(int result, int successMessageRes) {
        int messageRes;
        switch (result) {
            case CompetitionAdminRepository.OK:
                messageRes = successMessageRes;
                break;
            case CompetitionAdminRepository.ERR_OTHER_ACTIVE:
                messageRes = R.string.commission_error_other_active;
                break;
            case CompetitionAdminRepository.ERR_NO_ACTIVITIES:
                messageRes = R.string.commission_error_no_activities;
                break;
            case CompetitionAdminRepository.ERR_FINALIZED:
                messageRes = R.string.commission_error_finalized;
                break;
            case CompetitionAdminRepository.ERR_NOT_FINALIZED:
                messageRes = R.string.commission_error_not_finalized;
                break;
            case CompetitionAdminRepository.ERR_ALREADY_PUBLISHED:
                messageRes = R.string.commission_error_already_published;
                break;
            case CompetitionAdminRepository.ERR_PENDING:
                Toast.makeText(this, getString(R.string.commission_error_pending_format,
                                new CompetitionAdminRepository(this).countPending(competitionId)),
                        Toast.LENGTH_LONG).show();
                bind();
                return;
            default:
                messageRes = R.string.commission_error_state;
                break;
        }
        Toast.makeText(this, messageRes, Toast.LENGTH_LONG).show();
        bind();   // affiche le nouvel état (et remet les interrupteurs en cohérence en cas d'échec)
    }
}