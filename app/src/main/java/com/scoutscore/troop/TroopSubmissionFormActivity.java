package com.scoutscore.troop;

import android.app.DatePickerDialog;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;

import com.scoutscore.R;
import com.scoutscore.models.Competition;
import com.scoutscore.models.CompetitionActivity;
import com.scoutscore.models.Evidence;
import com.scoutscore.models.Submission;
import com.scoutscore.repositories.CompetitionRepository;
import com.scoutscore.repositories.EvidenceRepository;
import com.scoutscore.repositories.SubmissionRepository;
import com.scoutscore.utils.Constants;
import com.scoutscore.utils.DateUtils;
import com.scoutscore.utils.FileStorageHelper;
import com.scoutscore.utils.IntentKeys;
import com.scoutscore.utils.LabelHelper;
import com.scoutscore.utils.UiHelper;

import java.io.IOException;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class TroopSubmissionFormActivity extends TroopBaseActivity {

    private boolean registered;
    private Competition competition;
    private CompetitionActivity activity;

    private int submissionId = 0;           // 0 : pas encore enregistrée
    private String status = null;           // statut actuel (null : pas encore enregistrée)
    private String completionDate = null;   // format "yyyy-MM-dd"
    private boolean editable;

    private EditText etDescription;
    private EditText etDate;
    private EditText etObjectives;
    private LinearLayout llEvidence;
    private TextView tvNoEvidence;
    private TextView tvFormError;

    // Sélecteurs de fichiers (à déclarer avant que l'écran démarre)
    private final ActivityResultLauncher<String> photoPicker = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> onFilePicked(uri, Constants.FILE_PHOTO));

    private final ActivityResultLauncher<String> documentPicker = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> onFilePicked(uri, Constants.FILE_DOCUMENT));

    @Override
    protected void onCreateSecured(Bundle savedInstanceState) {
        setContentView(R.layout.activity_troop_submission_form);
        ((TextView) findViewById(R.id.tvHeaderTitle)).setText(R.string.troop_form_title);

        int activityId = getIntent().getIntExtra(IntentKeys.EXTRA_COMPETITION_ACTIVITY_ID, -1);
        CompetitionRepository repository = new CompetitionRepository(this);
        competition = repository.getActiveCompetition();
        activity = repository.getActivityById(activityId);

        if (competition == null || activity == null
                || activity.getCompetitionId() != competition.getId()
                || !activity.isVisibleToTroops()) {
            Toast.makeText(this, R.string.troop_detail_unavailable, Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        etDescription = findViewById(R.id.etDescription);
        etDate = findViewById(R.id.etDate);
        etObjectives = findViewById(R.id.etObjectives);
        llEvidence = findViewById(R.id.llEvidence);
        tvNoEvidence = findViewById(R.id.tvNoEvidence);
        tvFormError = findViewById(R.id.tvFormError);

        String reviewComment = loadSubmission();
        bindHeader(reviewComment);
        setupButtons();
        updateDateField();
        refreshEvidence();
    }

    // Charge la soumission existante et retourne le commentaire de la commission
    private String loadSubmission() {
        Submission s = new SubmissionRepository(this)
                .getByTroopAndActivity(getCurrentTroopId(), activity.getId());
        String reviewComment = null;
        if (s != null) {
            submissionId = s.getId();
            status = s.getStatus();
            completionDate = s.getCompletionDate();
            etDescription.setText(s.getDescription());
            etObjectives.setText(s.getAchievedObjectives());
            reviewComment = s.getReviewComment();
        }
        registered = new CompetitionRepository(this)
                .isTroopRegistered(competition.getId(), getCurrentTroopId());
        editable = (s == null || s.isEditableByTroop()) && competition.isSubmissionsOpen() && registered;
        return reviewComment;
    }

    private void bindHeader(String reviewComment) {
        ((TextView) findViewById(R.id.tvFormActivityTitle)).setText(activity.getTitleSnapshot());
        UiHelper.styleBadge(this, findViewById(R.id.tvFormType),
                LabelHelper.activityType(this, activity.getActivityType()),
                UiHelper.activityTypeColor(this, activity.getActivityType()));

        TextView tvStatus = findViewById(R.id.tvFormStatus);
        if (status == null) {
            UiHelper.styleBadge(this, tvStatus, getString(R.string.participation_not_started),
                    ContextCompat.getColor(this, R.color.status_draft));
        } else {
            UiHelper.styleBadge(this, tvStatus, LabelHelper.submissionStatus(this, status),
                    LabelHelper.statusColor(this, status));
        }

        // Les objectifs atteints ne concernent que les activités bonus
        findViewById(R.id.llObjectives).setVisibility(activity.isBonus() ? View.VISIBLE : View.GONE);

        // Commentaire de la commission (correction demandée ou motif du rejet)
        View cardComment = findViewById(R.id.cardComment);
        boolean showComment = reviewComment != null && !reviewComment.isEmpty()
                && (Constants.STATUS_REVISION_REQUESTED.equals(status)
                || Constants.STATUS_REJECTED.equals(status));
        cardComment.setVisibility(showComment ? View.VISIBLE : View.GONE);
        if (showComment) {
            ((TextView) findViewById(R.id.tvCommentLabel)).setText(
                    Constants.STATUS_REJECTED.equals(status)
                            ? R.string.troop_form_comment_rejected
                            : R.string.troop_form_comment_revision);
            ((TextView) findViewById(R.id.tvCommentText)).setText(reviewComment);
        }

        // Message explicatif quand l'écran est en lecture seule
        TextView tvNotice = findViewById(R.id.tvFormNotice);
        if (editable) {
            tvNotice.setVisibility(View.GONE);
        } else {
            int noticeRes;
            if (!registered && (status == null || Constants.STATUS_DRAFT.equals(status))) {
                noticeRes = R.string.troop_form_notice_not_registered;
            } else if (Constants.STATUS_VALIDATED.equals(status)) {
                noticeRes = R.string.troop_form_notice_validated;
            } else if (Constants.STATUS_REJECTED.equals(status)) {
                noticeRes = R.string.troop_form_notice_rejected;
            } else if (status == null || Constants.STATUS_DRAFT.equals(status)
                    || Constants.STATUS_REVISION_REQUESTED.equals(status)) {
                noticeRes = R.string.troop_form_notice_closed;
            } else {
                noticeRes = R.string.troop_form_notice_processing;
            }
            tvNotice.setText(noticeRes);
            tvNotice.setVisibility(View.VISIBLE);
        }
    }

    private void setupButtons() {
        if (!editable) {
            etDescription.setEnabled(false);
            etObjectives.setEnabled(false);
            etDate.setEnabled(false);
            findViewById(R.id.llEvidenceButtons).setVisibility(View.GONE);
            findViewById(R.id.llFormButtons).setVisibility(View.GONE);
            return;
        }

        etDate.setOnClickListener(v -> showDatePicker());
        ((Button) findViewById(R.id.btnAddPhoto)).setOnClickListener(v -> photoPicker.launch("image/*"));
        ((Button) findViewById(R.id.btnAddDocument)).setOnClickListener(v -> documentPicker.launch("application/pdf"));

        ((Button) findViewById(R.id.btnSaveDraft)).setOnClickListener(v -> {
            hideError();
            if (saveDraft()) {
                Toast.makeText(this, R.string.troop_form_draft_saved, Toast.LENGTH_SHORT).show();
            }
        });
        ((Button) findViewById(R.id.btnSubmit)).setOnClickListener(v -> onSubmitClicked());
    }

    // ---------- Date ----------

    private void showDatePicker() {
        Calendar cal = Calendar.getInstance();
        if (completionDate != null && DateUtils.isValidDate(completionDate)) {
            String[] parts = completionDate.split("-");
            cal.set(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]) - 1, Integer.parseInt(parts[2]));
        }
        DatePickerDialog dialog = new DatePickerDialog(this, (view, year, month, day) -> {
            completionDate = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day);
            updateDateField();
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH));
        dialog.getDatePicker().setMaxDate(System.currentTimeMillis());   // pas de date future
        dialog.show();
    }

    private void updateDateField() {
        etDate.setText(completionDate == null ? "" : DateUtils.formatDate(this, completionDate));
    }

    // ---------- Enregistrement et envoi ----------

    // Enregistre le brouillon (création ou mise à jour) ; retourne false en cas d'échec
    private boolean saveDraft() {
        Submission s = new Submission();
        s.setId(submissionId);
        s.setCompetitionId(competition.getId());
        s.setCompetitionActivityId(activity.getId());
        s.setDescription(etDescription.getText().toString().trim());
        s.setCompletionDate(completionDate);
        s.setAchievedObjectives(etObjectives.getText().toString().trim());

        long id;
        try {
            id = new SubmissionRepository(this).save(s, getCurrentTroopId());
        } catch (RuntimeException e) {
            id = -1;
        }
        if (id <= 0) {
            showError(R.string.troop_form_error_save);
            return false;
        }
        if (submissionId == 0) {
            submissionId = (int) id;
            status = Constants.STATUS_DRAFT;
        }
        return true;
    }

    private void onSubmitClicked() {
        hideError();
        if (etDescription.getText().toString().trim().isEmpty()) {
            showError(R.string.troop_form_error_description);
            return;
        }
        if (completionDate == null) {
            showError(R.string.troop_form_error_date);
            return;
        }
        if (activity.isBonus() && etObjectives.getText().toString().trim().isEmpty()) {
            showError(R.string.troop_form_error_objectives);
            return;
        }
        if (submissionId == 0 || new EvidenceRepository(this).count(submissionId) == 0) {
            showError(R.string.troop_form_error_evidence);
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle(R.string.troop_form_confirm_title)
                .setMessage(R.string.troop_form_confirm_message)
                .setPositiveButton(R.string.action_confirm, (dialog, which) -> doSubmit())
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    private void doSubmit() {
        if (!saveDraft()) {
            return;
        }
        boolean sent = new SubmissionRepository(this).submit(submissionId, getCurrentTroopId());
        if (!sent) {
            showError(R.string.troop_form_error_submit);
            return;
        }
        Toast.makeText(this, R.string.troop_form_submitted, Toast.LENGTH_LONG).show();
        finish();
    }

    // ---------- Pièces justificatives ----------

    private void onFilePicked(Uri uri, String fileType) {
        if (uri == null || !editable) {
            return;   // sélection annulée
        }
        hideError();
        if (!saveDraft()) {
            return;   // il faut une soumission enregistrée pour ranger le fichier
        }
        try {
            String path = Constants.FILE_PHOTO.equals(fileType)
                    ? FileStorageHelper.importImage(this, uri, submissionId)
                    : FileStorageHelper.importDocument(this, uri, submissionId);
            new EvidenceRepository(this).add(submissionId, path, fileType);
            refreshEvidence();
        } catch (IOException | RuntimeException | OutOfMemoryError e) {
            showError(R.string.troop_form_error_file);
        }
    }

    private void refreshEvidence() {
        llEvidence.removeAllViews();
        EvidenceRepository repository = new EvidenceRepository(this);
        List<Evidence> items = submissionId == 0
                ? new java.util.ArrayList<>() : repository.getBySubmission(submissionId);
        tvNoEvidence.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);

        LayoutInflater inflater = LayoutInflater.from(this);
        int thumbSize = (int) (56 * getResources().getDisplayMetrics().density);

        for (Evidence e : items) {
            View row = inflater.inflate(R.layout.item_evidence, llEvidence, false);
            ImageView ivThumb = row.findViewById(R.id.ivThumb);

            if (e.isPhoto()) {
                Bitmap thumb = FileStorageHelper.loadThumbnail(e.getFilePath(), thumbSize);
                if (thumb != null) {
                    ivThumb.setImageBitmap(thumb);
                } else {
                    ivThumb.setImageResource(R.drawable.ic_document);
                }
            } else {
                ivThumb.setImageResource(R.drawable.ic_document);
            }

            ((TextView) row.findViewById(R.id.tvEvidenceName))
                    .setText(FileStorageHelper.displayName(e.getFilePath()));
            ((TextView) row.findViewById(R.id.tvEvidenceType))
                    .setText(LabelHelper.fileType(this, e.getFileType()));

            TextView btnRemove = row.findViewById(R.id.btnRemove);
            if (editable) {
                btnRemove.setOnClickListener(v -> {
                    repository.delete(e.getId(), getCurrentTroopId());
                    refreshEvidence();
                });
            } else {
                btnRemove.setVisibility(View.GONE);
            }
            llEvidence.addView(row);
        }
    }

    // ---------- Messages ----------

    private void showError(int messageRes) {
        tvFormError.setText(messageRes);
        tvFormError.setVisibility(View.VISIBLE);
    }

    private void hideError() {
        tvFormError.setVisibility(View.GONE);
    }
}