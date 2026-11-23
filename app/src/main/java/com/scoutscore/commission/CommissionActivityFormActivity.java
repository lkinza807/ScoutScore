package com.scoutscore.commission;

import android.os.Bundle;
import android.text.Editable;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.widget.SwitchCompat;

import com.scoutscore.R;
import com.scoutscore.models.ActivityCatalog;
import com.scoutscore.models.Criterion;
import com.scoutscore.repositories.CatalogRepository;
import com.scoutscore.utils.FormatUtils;
import com.scoutscore.utils.IntentKeys;
import com.scoutscore.utils.ScoreCalculator;
import com.scoutscore.utils.SimpleTextWatcher;

import java.util.ArrayList;
import java.util.List;

// Création (aucun extra) ou modification (EXTRA_ACTIVITY_ID) d'une activité du catalogue
public class CommissionActivityFormActivity extends CommissionBaseActivity {

    private int activityId = 0;

    private EditText etTitle;
    private EditText etDescription;
    private EditText etCategory;
    private SwitchCompat swActive;
    private LinearLayout llCriteria;
    private TextView tvTotal;
    private TextView tvError;

    @Override
    protected void onCreateSecured(Bundle savedInstanceState) {
        setContentView(R.layout.activity_commission_activity_form);

        etTitle = findViewById(R.id.etActTitle);
        etDescription = findViewById(R.id.etActDescription);
        etCategory = findViewById(R.id.etActCategory);
        swActive = findViewById(R.id.swActActive);
        llCriteria = findViewById(R.id.llCriteria);
        tvTotal = findViewById(R.id.tvActTotal);
        tvError = findViewById(R.id.tvFormError);

        activityId = getIntent().getIntExtra(IntentKeys.EXTRA_ACTIVITY_ID, 0);
        CatalogRepository repository = new CatalogRepository(this);

        TextView tvHeader = findViewById(R.id.tvHeaderTitle);
        if (activityId == 0) {
            tvHeader.setText(R.string.commission_activity_form_new);
            swActive.setChecked(true);
            findViewById(R.id.tvSnapshotNote).setVisibility(View.GONE);
            addCriterionRow(null);   // un premier critère vide
        } else {
            tvHeader.setText(R.string.commission_activity_form_edit);
            ActivityCatalog a = repository.getById(activityId);
            if (a == null) {
                Toast.makeText(this, R.string.error_generic, Toast.LENGTH_LONG).show();
                finish();
                return;
            }
            etTitle.setText(a.getTitle());
            etDescription.setText(a.getDescription());
            etCategory.setText(a.getCategory());
            swActive.setChecked(a.isActive());
            for (Criterion c : repository.getCriteria(activityId)) {
                addCriterionRow(c);
            }
        }

        findViewById(R.id.btnAddCriterion).setOnClickListener(v -> addCriterionRow(null));
        findViewById(R.id.btnSave).setOnClickListener(v -> save());
        updateTotal();
    }

    // ---------- Critères ----------

    private void addCriterionRow(Criterion c) {
        View row = LayoutInflater.from(this).inflate(R.layout.item_criterion_edit, llCriteria, false);

        EditText etName = row.findViewById(R.id.etCritName);
        EditText etMax = row.findViewById(R.id.etCritMax);
        EditText etBien = row.findViewById(R.id.etCritBien);
        EditText etMoyen = row.findViewById(R.id.etCritMoyen);
        EditText etMediocre = row.findViewById(R.id.etCritMediocre);

        if (c != null) {
            etName.setText(c.getName());
            etMax.setText(trim(c.getMaxPoints()));
            etBien.setText(trim(c.getBienPercentage()));
            etMoyen.setText(trim(c.getMoyenPercentage()));
            etMediocre.setText(trim(c.getMediocrePercentage()));
        } else {
            etBien.setText("100");     // barème par défaut
            etMoyen.setText("50");
            etMediocre.setText("10");
        }

        // Le total se met à jour dès qu'un maximum change
        etMax.addTextChangedListener(new SimpleTextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                updateTotal();
            }
        });

        row.findViewById(R.id.btnCritRemove).setOnClickListener(v -> {
            llCriteria.removeView(row);
            updateTotal();
        });

        llCriteria.addView(row);
        updateTotal();
    }

    // 6.0 devient "6", 0.6 reste "0.6"
    private String trim(double value) {
        return value == Math.rint(value) ? String.valueOf((long) value) : String.valueOf(value);
    }

    private void updateTotal() {
        double total = 0;
        for (int i = 0; i < llCriteria.getChildCount(); i++) {
            double max = FormatUtils.parseNumber(
                    ((EditText) llCriteria.getChildAt(i).findViewById(R.id.etCritMax))
                            .getText().toString());
            if (!Double.isNaN(max) && max > 0) {
                total += max;
            }
        }
        tvTotal.setText(getString(R.string.commission_activity_total_format,
                FormatUtils.points(this, ScoreCalculator.round2(total))));
    }

    // Lit tous les blocs de critères à l'écran
    private List<Criterion> collectCriteria() {
        List<Criterion> list = new ArrayList<>();
        for (int i = 0; i < llCriteria.getChildCount(); i++) {
            View row = llCriteria.getChildAt(i);
            Criterion c = new Criterion();
            c.setName(((EditText) row.findViewById(R.id.etCritName)).getText().toString().trim());
            c.setMaxPoints(FormatUtils.parseNumber(
                    ((EditText) row.findViewById(R.id.etCritMax)).getText().toString()));
            c.setBienPercentage(FormatUtils.parseNumber(
                    ((EditText) row.findViewById(R.id.etCritBien)).getText().toString()));
            c.setMoyenPercentage(FormatUtils.parseNumber(
                    ((EditText) row.findViewById(R.id.etCritMoyen)).getText().toString()));
            c.setMediocrePercentage(FormatUtils.parseNumber(
                    ((EditText) row.findViewById(R.id.etCritMediocre)).getText().toString()));
            list.add(c);
        }
        return list;
    }

    // ---------- Enregistrement ----------

    private void save() {
        tvError.setVisibility(View.GONE);

        String title = etTitle.getText().toString().trim();
        String category = etCategory.getText().toString().trim();
        if (title.isEmpty()) {
            showError(R.string.commission_form_error_title);
            return;
        }
        if (category.isEmpty()) {
            showError(R.string.commission_activity_error_category);
            return;
        }
        List<Criterion> criteria = collectCriteria();
        if (criteria.isEmpty()) {
            showError(R.string.commission_activity_error_no_criteria);
            return;
        }

        ActivityCatalog a = new ActivityCatalog();
        a.setId(activityId);
        a.setTitle(title);
        a.setDescription(etDescription.getText().toString().trim());
        a.setCategory(category);
        a.setActive(swActive.isChecked());

        int result = new CatalogRepository(this).save(a, criteria);
        switch (result) {
            case CatalogRepository.OK:
                Toast.makeText(this, R.string.commission_activity_saved, Toast.LENGTH_SHORT).show();
                finish();
                break;
            case CatalogRepository.ERR_NO_CRITERIA:
                showError(R.string.commission_activity_error_no_criteria);
                break;
            case CatalogRepository.ERR_SCALE:
                showError(R.string.commission_activity_error_scale);
                break;
            case CatalogRepository.ERR_VALIDATION:
                showError(R.string.commission_activity_error_criterion);
                break;
            default:
                showError(R.string.error_generic);
                break;
        }
    }

    private void showError(int messageRes) {
        tvError.setText(messageRes);
        tvError.setVisibility(View.VISIBLE);
    }
}