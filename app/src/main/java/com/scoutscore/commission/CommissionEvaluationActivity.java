package com.scoutscore.commission;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;

import com.scoutscore.R;
import com.scoutscore.models.CompetitionActivity;
import com.scoutscore.models.CompetitionCriterion;
import com.scoutscore.models.CriterionInput;
import com.scoutscore.models.Submission;
import com.scoutscore.models.Troop;
import com.scoutscore.repositories.CompetitionRepository;
import com.scoutscore.repositories.SubmissionReviewRepository;
import com.scoutscore.repositories.TroopRepository;
import com.scoutscore.utils.Constants;
import com.scoutscore.utils.FormatUtils;
import com.scoutscore.utils.IntentKeys;
import com.scoutscore.utils.LabelHelper;
import com.scoutscore.utils.ScoreCalculator;

import java.util.ArrayList;
import java.util.List;

public class CommissionEvaluationActivity extends CommissionBaseActivity {

    private static final String STATE_LEVELS = "state_levels";
    private static final String STATE_MANUALS = "state_manuals";

    private int submissionId;
    private CompetitionActivity activity;
    private List<CompetitionCriterion> criteria;

    // État de l'évaluation, un élément par critère
    private String[] levels;        // null, BIEN, MOYEN, MEDIOCRE ou MANUAL
    private String[] manualTexts;   // texte saisi en mode manuel

    private TextView[] tvPoints;
    private EditText[] etManuals;

    private TextView tvEvalProgress;
    private TextView tvEvalTotal;
    private Button btnRecap;

    @Override
    protected void onCreateSecured(Bundle savedInstanceState) {
        setContentView(R.layout.activity_commission_evaluation);
        ((TextView) findViewById(R.id.tvHeaderTitle)).setText(R.string.eval_title);
        submissionId = getIntent().getIntExtra(IntentKeys.EXTRA_SUBMISSION_ID, -1);

        // Seule une soumission "en cours d'évaluation" peut être notée
        SubmissionReviewRepository repository = new SubmissionReviewRepository(this);
        Submission s = repository.getSubmission(submissionId);
        if (s == null || !Constants.STATUS_UNDER_EVALUATION.equals(s.getStatus())) {
            Toast.makeText(this, R.string.eval_error_not_ready, Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        CompetitionRepository competitions = new CompetitionRepository(this);
        activity = competitions.getActivityById(s.getCompetitionActivityId());
        Troop troop = new TroopRepository(this).getById(s.getTroopId());
        criteria = activity == null ? new ArrayList<>() : competitions.getCriteria(activity.getId());
        if (activity == null || troop == null || criteria.isEmpty()) {
            Toast.makeText(this, R.string.error_generic, Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        ((TextView) findViewById(R.id.tvEvalTroop)).setText(troop.getName());
        ((TextView) findViewById(R.id.tvEvalActivity)).setText(activity.getTitleSnapshot());
        ((TextView) findViewById(R.id.tvEvalMax)).setText(getString(
                R.string.troop_activity_max_format,
                FormatUtils.number(this, activity.getMaxPointsSnapshot())));
        tvEvalProgress = findViewById(R.id.tvEvalProgress);
        tvEvalTotal = findViewById(R.id.tvEvalTotal);
        btnRecap = findViewById(R.id.btnRecap);

        // État vide, ou restauré après une rotation de l'écran
        int count = criteria.size();
        levels = new String[count];
        manualTexts = new String[count];
        if (savedInstanceState != null) {
            String[] savedLevels = savedInstanceState.getStringArray(STATE_LEVELS);
            String[] savedManuals = savedInstanceState.getStringArray(STATE_MANUALS);
            if (savedLevels != null && savedLevels.length == count) {
                levels = savedLevels;
            }
            if (savedManuals != null && savedManuals.length == count) {
                manualTexts = savedManuals;
            }
        }

        buildCriteriaViews();
        btnRecap.setOnClickListener(v -> showRecap());
        refreshTotals();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (levels != null) {
            outState.putStringArray(STATE_LEVELS, levels);
            outState.putStringArray(STATE_MANUALS, manualTexts);
        }
    }

    // ---------- Construction de l'écran ----------

    private void buildCriteriaViews() {
        LinearLayout container = findViewById(R.id.llEvalCriteria);
        container.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);

        int count = criteria.size();
        tvPoints = new TextView[count];
        etManuals = new EditText[count];

        for (int i = 0; i < count; i++) {
            final int index = i;
            CompetitionCriterion c = criteria.get(i);

            View row = inflater.inflate(R.layout.item_eval_criterion, container, false);
            row.setSaveFromParentEnabled(false);   // on gère nous-mêmes l'état de chaque ligne

            ((TextView) row.findViewById(R.id.tvEvalCriterionName)).setText(c.getName());
            ((TextView) row.findViewById(R.id.tvEvalCriterionMax)).setText(getString(
                    R.string.troop_activity_max_format, FormatUtils.number(this, c.getMaxPoints())));

            RadioGroup rg = row.findViewById(R.id.rgLevel);
            ((RadioButton) row.findViewById(R.id.rbBien)).setText(levelText(Constants.LEVEL_BIEN, c.getBienPoints()));
            ((RadioButton) row.findViewById(R.id.rbMoyen)).setText(levelText(Constants.LEVEL_MOYEN, c.getMoyenPoints()));
            ((RadioButton) row.findViewById(R.id.rbMediocre)).setText(levelText(Constants.LEVEL_MEDIOCRE, c.getMediocrePoints()));
            ((RadioButton) row.findViewById(R.id.rbManual)).setText(R.string.level_manual);

            EditText et = row.findViewById(R.id.etManual);
            et.setHint(getString(R.string.eval_manual_hint, FormatUtils.number(this, c.getMaxPoints())));
            etManuals[i] = et;
            tvPoints[i] = row.findViewById(R.id.tvCriterionPoints);

            // Restauration de l'état (avant d'attacher les écouteurs : aucun événement parasite)
            if (manualTexts[i] != null) {
                et.setText(manualTexts[i]);
            }
            if (levels[i] != null) {
                rg.check(radioIdFor(levels[i]));
            }
            et.setVisibility(Constants.MODE_MANUAL.equals(levels[i]) ? View.VISIBLE : View.GONE);
            checkManualRange(i);

            // Un choix de niveau : mise à jour immédiate
            rg.setOnCheckedChangeListener((group, checkedId) -> {
                levels[index] = levelFor(checkedId);
                etManuals[index].setVisibility(
                        Constants.MODE_MANUAL.equals(levels[index]) ? View.VISIBLE : View.GONE);
                refreshTotals();
            });

            // Une note manuelle saisie : mise à jour immédiate
            et.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                }

                @Override
                public void afterTextChanged(Editable s) {
                    manualTexts[index] = s.toString();
                    checkManualRange(index);
                    refreshTotals();
                }
            });

            container.addView(row);
        }
    }

    private String levelText(String level, double points) {
        return getString(R.string.eval_level_format,
                LabelHelper.evaluationLevel(this, level), FormatUtils.points(this, points));
    }

    private int radioIdFor(String level) {
        switch (level) {
            case Constants.LEVEL_BIEN:
                return R.id.rbBien;
            case Constants.LEVEL_MOYEN:
                return R.id.rbMoyen;
            case Constants.LEVEL_MEDIOCRE:
                return R.id.rbMediocre;
            default:
                return R.id.rbManual;
        }
    }

    private String levelFor(int radioId) {
        if (radioId == R.id.rbBien) {
            return Constants.LEVEL_BIEN;
        }
        if (radioId == R.id.rbMoyen) {
            return Constants.LEVEL_MOYEN;
        }
        if (radioId == R.id.rbMediocre) {
            return Constants.LEVEL_MEDIOCRE;
        }
        if (radioId == R.id.rbManual) {
            return Constants.MODE_MANUAL;
        }
        return null;
    }

    // ---------- Calculs ----------

    private Double parseManual(String text) {
        if (text == null) {
            return null;
        }
        String t = text.trim().replace(',', '.');
        if (t.isEmpty()) {
            return null;
        }
        try {
            double value = Double.parseDouble(t);
            return (Double.isNaN(value) || Double.isInfinite(value)) ? null : value;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    // Points d'un critère, ou null s'il n'est pas (correctement) évalué
    private Double pointsOf(int i) {
        String level = levels[i];
        if (level == null) {
            return null;
        }
        CompetitionCriterion c = criteria.get(i);
        if (Constants.MODE_MANUAL.equals(level)) {
            Double value = parseManual(manualTexts[i]);
            if (value == null || !ScoreCalculator.isValidManual(value, c.getMaxPoints())) {
                return null;
            }
            return ScoreCalculator.round2(value);
        }
        double percentage = ScoreCalculator.percentageForLevel(level,
                c.getBienPercentage(), c.getMoyenPercentage(), c.getMediocrePercentage());
        return ScoreCalculator.levelPoints(c.getMaxPoints(), percentage);
    }

    // Affiche une erreur dans le champ si la note manuelle sort de 0..maximum
    private void checkManualRange(int index) {
        EditText et = etManuals[index];
        String text = manualTexts[index];
        if (text == null || text.trim().isEmpty()) {
            et.setError(null);
            return;
        }
        double max = criteria.get(index).getMaxPoints();
        Double value = parseManual(text);
        if (value == null || !ScoreCalculator.isValidManual(value, max)) {
            et.setError(getString(R.string.eval_error_manual_range, FormatUtils.number(this, max)));
        } else {
            et.setError(null);
        }
    }

    // Recalcule tout après CHAQUE choix
    private void refreshTotals() {
        double total = 0;
        int evaluated = 0;

        for (int i = 0; i < criteria.size(); i++) {
            Double points = pointsOf(i);
            double max = criteria.get(i).getMaxPoints();
            if (points == null) {
                tvPoints[i].setText(R.string.eval_not_evaluated);
                tvPoints[i].setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
            } else {
                evaluated++;
                total += points;
                tvPoints[i].setText(getString(R.string.eval_awarded_format,
                        FormatUtils.number(this, points), FormatUtils.number(this, max)));
                tvPoints[i].setTextColor(ContextCompat.getColor(this, R.color.scout_red));
            }
        }

        total = ScoreCalculator.clampTotal(total, activity.getMaxPointsSnapshot());
        tvEvalTotal.setText(getString(R.string.eval_total_format,
                FormatUtils.number(this, total),
                FormatUtils.number(this, activity.getMaxPointsSnapshot())));
        tvEvalProgress.setText(getString(R.string.eval_progress_format, evaluated, criteria.size()));

        // Impossible d'aller plus loin tant que tous les critères ne sont pas évalués
        btnRecap.setEnabled(evaluated == criteria.size());
    }

    // ---------- Récapitulatif, confirmation, validation ----------

    private void showRecap() {
        StringBuilder message = new StringBuilder();
        double total = 0;

        for (int i = 0; i < criteria.size(); i++) {
            Double points = pointsOf(i);
            if (points == null) {
                Toast.makeText(this, R.string.eval_error_incomplete, Toast.LENGTH_LONG).show();
                return;
            }
            CompetitionCriterion c = criteria.get(i);
            total += points;
            message.append(getString(R.string.eval_recap_line, c.getName(),
                            LabelHelper.evaluationLevel(this, levels[i]),
                            FormatUtils.number(this, points),
                            FormatUtils.number(this, c.getMaxPoints())))
                    .append('\n');
        }

        total = ScoreCalculator.clampTotal(total, activity.getMaxPointsSnapshot());
        final String totalText = FormatUtils.number(this, total);
        final String maxText = FormatUtils.number(this, activity.getMaxPointsSnapshot());

        message.append('\n').append(getString(R.string.eval_total_format, totalText, maxText));

        new AlertDialog.Builder(this)
                .setTitle(R.string.eval_recap_title)
                .setMessage(message.toString())
                .setPositiveButton(R.string.eval_recap_continue,
                        (dialog, which) -> showFinalConfirmation(totalText, maxText))
                .setNegativeButton(R.string.action_back, null)
                .show();
    }

    // Dernière confirmation : après elle, la note est officielle et verrouillée
    private void showFinalConfirmation(String totalText, String maxText) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.eval_confirm_title)
                .setMessage(getString(R.string.eval_confirm_message, totalText, maxText))
                .setPositiveButton(R.string.eval_confirm_ok, (dialog, which) -> doValidate())
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    private void doValidate() {
        List<CriterionInput> inputs = new ArrayList<>();
        for (int i = 0; i < criteria.size(); i++) {
            int criterionId = criteria.get(i).getId();
            if (levels[i] == null) {
                Toast.makeText(this, R.string.eval_error_incomplete, Toast.LENGTH_LONG).show();
                return;
            }
            if (Constants.MODE_MANUAL.equals(levels[i])) {
                Double value = parseManual(manualTexts[i]);
                if (value == null) {
                    Toast.makeText(this, R.string.eval_error_value, Toast.LENGTH_LONG).show();
                    return;
                }
                inputs.add(CriterionInput.manual(criterionId, value));
            } else {
                inputs.add(CriterionInput.level(criterionId, levels[i]));
            }
        }

        btnRecap.setEnabled(false);   // évite un double appui
        int result = new SubmissionReviewRepository(this)
                .validate(submissionId, getCurrentUserId(), inputs);

        if (result == SubmissionReviewRepository.OK) {
            Toast.makeText(this, R.string.eval_toast_validated, Toast.LENGTH_LONG).show();
            finish();   // retour à l'examen, qui affiche la note officielle
            return;
        }

        int messageRes;
        switch (result) {
            case SubmissionReviewRepository.ERR_STATE:
                messageRes = R.string.commission_error_state;
                break;
            case SubmissionReviewRepository.ERR_CLOSED:
                messageRes = R.string.commission_error_closed;
                break;
            case SubmissionReviewRepository.ERR_INCOMPLETE:
                messageRes = R.string.eval_error_incomplete;
                break;
            case SubmissionReviewRepository.ERR_VALUE:
                messageRes = R.string.eval_error_value;
                break;
            default:
                messageRes = R.string.error_generic;
                break;
        }
        Toast.makeText(this, messageRes, Toast.LENGTH_LONG).show();
        refreshTotals();   // réactive le bouton
    }
}