package com.scoutscore.commission;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.scoutscore.R;
import com.scoutscore.models.ActivityCatalog;
import com.scoutscore.repositories.CatalogRepository;
import com.scoutscore.utils.FormatUtils;
import com.scoutscore.utils.IntentKeys;
import com.scoutscore.utils.UiHelper;

import java.util.List;

public class CommissionCatalogActivity extends CommissionBaseActivity {

    private boolean ready = false;
    private LinearLayout llList;
    private TextView tvEmpty;

    @Override
    protected void onCreateSecured(Bundle savedInstanceState) {
        setContentView(R.layout.activity_commission_catalog);
        ((TextView) findViewById(R.id.tvHeaderTitle)).setText(R.string.commission_catalog_title);
        llList = findViewById(R.id.llList);
        tvEmpty = findViewById(R.id.tvEmpty);

        findViewById(R.id.btnNewActivity).setOnClickListener(v ->
                startActivity(new Intent(this, CommissionActivityFormActivity.class)));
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
        llList.removeAllViews();
        CatalogRepository repository = new CatalogRepository(this);
        List<ActivityCatalog> items = repository.getAll();
        tvEmpty.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);

        LayoutInflater inflater = LayoutInflater.from(this);
        for (ActivityCatalog a : items) {
            View row = inflater.inflate(R.layout.item_commission_catalog, llList, false);

            ((TextView) row.findViewById(R.id.tvCatTitle)).setText(a.getTitle());
            ((TextView) row.findViewById(R.id.tvCatCategory)).setText(a.getCategory());
            ((TextView) row.findViewById(R.id.tvCatInfo)).setText(getString(
                    R.string.commission_catalog_info_format,
                    FormatUtils.points(this, a.getMaxPoints()),
                    repository.countCriteria(a.getId())));
            UiHelper.styleBadge(this, row.findViewById(R.id.tvCatStatus),
                    getString(a.isActive() ? R.string.catalog_active : R.string.catalog_inactive),
                    ContextCompat.getColor(this,
                            a.isActive() ? R.color.status_validated : R.color.status_draft));

            final int activityId = a.getId();
            row.setOnClickListener(v -> {
                Intent intent = new Intent(this, CommissionActivityFormActivity.class);
                intent.putExtra(IntentKeys.EXTRA_ACTIVITY_ID, activityId);
                startActivity(intent);
            });
            llList.addView(row);
        }
    }
}