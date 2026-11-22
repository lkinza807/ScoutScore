package com.scoutscore.commission;

import android.content.ActivityNotFoundException;
import android.content.Intent;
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

import androidx.appcompat.app.AlertDialog;
import androidx.core.content.FileProvider;

import com.scoutscore.R;
import com.scoutscore.models.CompetitionActivity;
import com.scoutscore.models.Evidence;
import com.scoutscore.models.Submission;
import com.scoutscore.models.Troop;
import com.scoutscore.repositories.CompetitionRepository;
import com.scoutscore.repositories.EvidenceRepository;
import com.scoutscore.repositories.SubmissionReviewRepository;
import com.scoutscore.repositories.TroopRepository;
import com.scoutscore.utils.Constants;
import com.scoutscore.utils.DateUtils;
import com.scoutscore.utils.FileStorageHelper;
import com.scoutscore.utils.FormatUtils;
import com.scoutscore.utils.IntentKeys;
import com.scoutscore.utils.LabelHelper;
import com.scoutscore.utils.UiHelper;
import com.scoutscore.models.CriterionScoreRow;
import com.scoutscore.repositories.ScoreRepository;

import java.io.File;

public class CommissionReviewActivity extends CommissionBaseActivity {

    private boolean ready = false;
    private int submissionId;

    @Override
    protected void onCreateSecured(Bundle savedInstanceState) {
        setContentView(R.layout.activity_commission_review);
        ((TextView) findViewById(R.id.tvHeaderTitle)).setText(R.string.commission_review_title);
        submissionId = getIntent().getIntExtra(IntentKeys.EXTRA_SUBMISSION_ID, -1);
        ready = true;
    }

    // On recharge à chaque retour : le statut change après chaque décision
    @Override
    protected void onResume() {
        super.onResume();
        if (ready) {
            bind();
        }
    }

    private void bind() {
        SubmissionReviewRepository repository = new SubmissionReviewRepository(this);
        Submission s = repository.getSubmission(submissionId);
        // Un brouillon appartient encore à la troupe : la commission ne le voit pas
        if (s == null || s.isDraft()) {
            Toast.makeText(this, R.string.error_generic, Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        Troop troop = new TroopRepository(this).getById(s.getTroopId());
        CompetitionActivity activity = new CompetitionRepository(this).getActivityById(s.getCompetitionActivityId());
        if (troop == null || activity == null) {
            Toast.makeText(this, R.string.error_generic, Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        ((TextView) findViewById(R.id.tvReviewTroop)).setText(troop.getName());
        ((TextView) findViewById(R.id.tvReviewActivity)).setText(activity.getTitleSnapshot());
        ((TextView) findViewById(R.id.tvReviewMax)).setText(getString(
                R.string.troop_activity_max_format,
                FormatUtils.number(this, activity.getMaxPointsSnapshot())));
        UiHelper.styleBadge(this, findViewById(R.id.tvReviewType),
                LabelHelper.activityType(this, activity.getActivityType()),
                UiHelper.activityTypeColor(this, activity.getActivityType()));
        UiHelper.styleBadge(this, findViewById(R.id.tvReviewStatus),
                LabelHelper.submissionStatus(this, s.getStatus()),
                LabelHelper.statusColor(this, s.getStatus()));

        ((TextView) findViewById(R.id.tvReviewSubmittedAt))
                .setText(FormatUtils.dateOrDateTime(this, s.getSubmittedAt()));
        ((TextView) findViewById(R.id.tvReviewCompletionDate))
                .setText(DateUtils.formatDate(this, s.getCompletionDate()));
        ((TextView) findViewById(R.id.tvReviewDescription)).setText(s.getDescription());

        String objectives = s.getAchievedObjectives();
        boolean hasObjectives = objectives != null && !objectives.trim().isEmpty();
        findViewById(R.id.llObjectivesBlock).setVisibility(hasObjectives ? View.VISIBLE : View.GONE);
        if (hasObjectives) {
            ((TextView) findViewById(R.id.tvReviewObjectives)).setText(objectives);
        }

        bindComment(s);
        bindScore(s, activity);
        fillEvidence();
        bindActions(s);
    }
    // Note officielle et son détail, affichés seulement pour une soumission validée
    private void bindScore(Submission s, CompetitionActivity activity) {
        View card = findViewById(R.id.cardReviewScore);
        ScoreRepository scores = new ScoreRepository(this);
        Double finalScore = Constants.STATUS_VALIDATED.equals(s.getStatus())
                ? scores.getFinalScore(s.getId()) : null;

        if (finalScore == null) {
            card.setVisibility(View.GONE);
            return;
        }
        card.setVisibility(View.VISIBLE);

        ((TextView) findViewById(R.id.tvReviewScoreTotal)).setText(getString(
                R.string.score_fraction_format,
                FormatUtils.number(this, finalScore),
                FormatUtils.number(this, activity.getMaxPointsSnapshot())));
        ((TextView) findViewById(R.id.tvReviewScoreDate)).setText(getString(
                R.string.review_score_validated_at,
                FormatUtils.dateOrDateTime(this, scores.getValidatedAt(s.getId()))));

        LinearLayout lines = findViewById(R.id.llReviewScoreLines);
        lines.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);
        for (CriterionScoreRow row : scores.getCriterionRows(s.getId())) {
            TextView line = (TextView) inflater.inflate(R.layout.item_score_line, lines, false);
            String level = row.isManual() ? Constants.MODE_MANUAL : row.getLevel();
            line.setText(getString(R.string.eval_recap_line, row.getName(),
                    LabelHelper.evaluationLevel(this, level),
                    FormatUtils.number(this, row.getAwardedPoints()),
                    FormatUtils.number(this, row.getMaxPoints())));
            lines.addView(line);
        }
    }
    private void bindComment(Submission s) {
        View card = findViewById(R.id.cardReviewComment);
        String comment = s.getReviewComment();
        boolean show = comment != null && !comment.isEmpty()
                && (Constants.STATUS_REVISION_REQUESTED.equals(s.getStatus())
                || Constants.STATUS_REJECTED.equals(s.getStatus()));
        card.setVisibility(show ? View.VISIBLE : View.GONE);
        if (show) {
            ((TextView) findViewById(R.id.tvReviewCommentLabel)).setText(
                    Constants.STATUS_REJECTED.equals(s.getStatus())
                            ? R.string.commission_review_rejected_label
                            : R.string.commission_review_revision_label);
            ((TextView) findViewById(R.id.tvReviewCommentText)).setText(comment);
        }
    }

    private void fillEvidence() {
        LinearLayout container = findViewById(R.id.llReviewEvidence);
        container.removeAllViews();
        java.util.List<Evidence> items = new EvidenceRepository(this).getBySubmission(submissionId);
        findViewById(R.id.tvReviewNoEvidence).setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);

        LayoutInflater inflater = LayoutInflater.from(this);
        int thumbSize = (int) (56 * getResources().getDisplayMetrics().density);

        for (Evidence e : items) {
            View row = inflater.inflate(R.layout.item_evidence, container, false);
            ImageView ivThumb = row.findViewById(R.id.ivThumb);

            Bitmap thumb = e.isPhoto() ? FileStorageHelper.loadThumbnail(e.getFilePath(), thumbSize) : null;
            if (thumb != null) {
                ivThumb.setImageBitmap(thumb);
            } else {
                ivThumb.setImageResource(R.drawable.ic_document);
            }

            ((TextView) row.findViewById(R.id.tvEvidenceName))
                    .setText(FileStorageHelper.displayName(e.getFilePath()));
            ((TextView) row.findViewById(R.id.tvEvidenceType))
                    .setText(LabelHelper.fileType(this, e.getFileType()));
            row.findViewById(R.id.btnRemove).setVisibility(View.GONE);   // la commission ne supprime rien

            row.setOnClickListener(v -> openFile(e));
            container.addView(row);
        }
    }

    // Ouvre le fichier avec l'application du téléphone (galerie, lecteur PDF...)
    private void openFile(Evidence e) {
        File file = new File(e.getFilePath());
        if (!file.exists()) {
            Toast.makeText(this, R.string.commission_error_file_missing, Toast.LENGTH_LONG).show();
            return;
        }
        try {
            Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", file);
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(uri, e.isPhoto() ? "image/jpeg" : "application/pdf");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(intent);
        } catch (ActivityNotFoundException | IllegalArgumentException ex) {
            Toast.makeText(this, R.string.commission_error_open_file, Toast.LENGTH_LONG).show();
        }
    }

    // ---------- Actions selon le statut ----------

    // Boîte de dialogue avec un commentaire obligatoire (correction ou motif de rejet)

    private void showCommentDialog(boolean reject) {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_comment, null);
        EditText etComment = view.findViewById(R.id.etComment);
        etComment.setHint(reject ? R.string.commission_dialog_reject_hint
                : R.string.commission_dialog_revision_hint);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(reject ? R.string.commission_dialog_reject_title
                        : R.string.commission_dialog_revision_title)
                .setView(view)
                .setPositiveButton(R.string.action_confirm, null)   // le clic est défini plus bas
                .setNegativeButton(R.string.action_cancel, null)
                .create();

        // On garde la boîte ouverte tant que le commentaire est vide
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> {
                    String comment = etComment.getText().toString().trim();
                    if (comment.isEmpty()) {
                        etComment.setError(getString(R.string.commission_comment_required));
                        return;
                    }
                    dialog.dismiss();
                    SubmissionReviewRepository repository = new SubmissionReviewRepository(this);
                    int evaluatorId = getCurrentUserId();
                    if (reject) {
                        handleResult(repository.reject(submissionId, evaluatorId, comment),
                                R.string.commission_toast_rejected);
                    } else {
                        handleResult(repository.requestRevision(submissionId, evaluatorId, comment),
                                R.string.commission_toast_revision);
                    }
                }));
        dialog.show();
    }
    private void handleResult(int result, int successMessageRes) {
        int messageRes;
        switch (result) {
            case SubmissionReviewRepository.OK:
                messageRes = successMessageRes;
                break;
            case SubmissionReviewRepository.ERR_STATE:
                messageRes = R.string.commission_error_state;
                break;
            case SubmissionReviewRepository.ERR_CLOSED:
                messageRes = R.string.commission_error_closed;
                break;
            case SubmissionReviewRepository.ERR_COMMENT:
                messageRes = R.string.commission_comment_required;
                break;
            default:
                messageRes = R.string.error_generic;
                break;
        }
        Toast.makeText(this, messageRes, Toast.LENGTH_LONG).show();
        bind();   // affiche le nouveau statut
    }

    private void bindActions(Submission s) {
        boolean submitted = Constants.STATUS_SUBMITTED.equals(s.getStatus());
        boolean underEvaluation = Constants.STATUS_UNDER_EVALUATION.equals(s.getStatus());

        findViewById(R.id.llReviewActions).setVisibility(
                submitted || underEvaluation ? View.VISIBLE : View.GONE);

        Button btnStart = findViewById(R.id.btnStartEval);
        btnStart.setVisibility(submitted ? View.VISIBLE : View.GONE);
        btnStart.setOnClickListener(v -> handleResult(
                new SubmissionReviewRepository(this).startEvaluation(submissionId),
                R.string.commission_toast_started));

        // La notation n'est possible que pendant l'évaluation
        Button btnEvaluate = findViewById(R.id.btnEvaluate);
        btnEvaluate.setVisibility(underEvaluation ? View.VISIBLE : View.GONE);
        btnEvaluate.setOnClickListener(v -> {
            Intent intent = new Intent(this, CommissionEvaluationActivity.class);
            intent.putExtra(IntentKeys.EXTRA_SUBMISSION_ID, submissionId);
            startActivity(intent);
        });

        findViewById(R.id.btnRevision).setOnClickListener(v -> showCommentDialog(false));
        findViewById(R.id.btnReject).setOnClickListener(v -> showCommentDialog(true));
    }
}