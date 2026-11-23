package com.scoutscore.commission;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.scoutscore.R;
import com.scoutscore.models.Competition;
import com.scoutscore.repositories.CompetitionAdminRepository;
import com.scoutscore.repositories.CompetitionRepository;
import com.scoutscore.utils.DateUtils;
import com.scoutscore.utils.IntentKeys;

import java.util.Calendar;
import java.util.Locale;
import java.util.function.Consumer;

// Création (aucun extra) ou modification (EXTRA_COMPETITION_ID) d'une compétition
public class CommissionCompetitionFormActivity extends CommissionBaseActivity {

    private int competitionId = 0;
    private String startDate = null;
    private String endDate = null;

    private EditText etTitle;
    private EditText etYear;
    private EditText etStart;
    private EditText etEnd;
    private TextView tvError;

    @Override
    protected void onCreateSecured(Bundle savedInstanceState) {
        setContentView(R.layout.activity_commission_competition_form);

        etTitle = findViewById(R.id.etCompTitle);
        etYear = findViewById(R.id.etCompYear);
        etStart = findViewById(R.id.etCompStart);
        etEnd = findViewById(R.id.etCompEnd);
        tvError = findViewById(R.id.tvFormError);

        competitionId = getIntent().getIntExtra(IntentKeys.EXTRA_COMPETITION_ID, 0);

        if (competitionId == 0) {
            ((TextView) findViewById(R.id.tvHeaderTitle)).setText(R.string.commission_competition_form_new);
            etYear.setText(String.valueOf(Calendar.getInstance().get(Calendar.YEAR)));
        } else {
            ((TextView) findViewById(R.id.tvHeaderTitle)).setText(R.string.commission_competition_form_edit);
            Competition c = new CompetitionRepository(this).getById(competitionId);
            if (c == null || c.isFinalized()) {
                Toast.makeText(this, R.string.commission_error_finalized, Toast.LENGTH_LONG).show();
                finish();
                return;
            }
            etTitle.setText(c.getTitle());
            etYear.setText(String.valueOf(c.getYear()));
            startDate = c.getStartDate();
            endDate = c.getEndDate();
        }
        refreshDateFields();

        etStart.setOnClickListener(v -> pickDate(startDate, date -> {
            startDate = date;
            refreshDateFields();
        }));
        etEnd.setOnClickListener(v -> pickDate(endDate, date -> {
            endDate = date;
            refreshDateFields();
        }));
        findViewById(R.id.btnSave).setOnClickListener(v -> save());
    }

    private void refreshDateFields() {
        etStart.setText(startDate == null ? "" : DateUtils.formatDate(this, startDate));
        etEnd.setText(endDate == null ? "" : DateUtils.formatDate(this, endDate));
    }

    private void pickDate(String current, Consumer<String> onPicked) {
        Calendar cal = Calendar.getInstance();
        if (current != null && DateUtils.isValidDate(current)) {
            String[] parts = current.split("-");
            cal.set(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]) - 1,
                    Integer.parseInt(parts[2]));
        }
        new DatePickerDialog(this, (view, year, month, day) ->
                onPicked.accept(String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day)),
                cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH))
                .show();
    }

    private void save() {
        tvError.setVisibility(View.GONE);

        String title = etTitle.getText().toString().trim();
        if (title.isEmpty()) {
            showError(R.string.commission_form_error_title);
            return;
        }
        int year;
        try {
            year = Integer.parseInt(etYear.getText().toString().trim());
        } catch (NumberFormatException e) {
            showError(R.string.commission_form_error_year);
            return;
        }
        if (year < 2000 || year > 2100) {
            showError(R.string.commission_form_error_year);
            return;
        }
        if (startDate == null) {
            showError(R.string.commission_form_error_start);
            return;
        }
        if (endDate == null) {
            showError(R.string.commission_form_error_end);
            return;
        }
        if (!DateUtils.isEndNotBeforeStart(startDate, endDate)) {
            showError(R.string.commission_form_error_dates);
            return;
        }

        CompetitionAdminRepository repository = new CompetitionAdminRepository(this);
        int result = competitionId == 0
                ? repository.create(title, year, startDate, endDate)
                : repository.update(competitionId, title, year, startDate, endDate);

        if (result == CompetitionAdminRepository.OK) {
            Toast.makeText(this, R.string.commission_form_saved, Toast.LENGTH_SHORT).show();
            finish();
        } else if (result == CompetitionAdminRepository.ERR_FINALIZED) {
            showError(R.string.commission_error_finalized);
        } else if (result == CompetitionAdminRepository.ERR_VALIDATION) {
            showError(R.string.commission_form_error_dates);
        } else {
            showError(R.string.error_generic);
        }
    }

    private void showError(int messageRes) {
        tvError.setText(messageRes);
        tvError.setVisibility(View.VISIBLE);
    }
}