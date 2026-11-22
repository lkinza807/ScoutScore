package com.scoutscore.commission;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.scoutscore.R;
import com.scoutscore.auth.SessionManager;
import com.scoutscore.models.CommissionStats;
import com.scoutscore.models.Competition;
import com.scoutscore.models.Notification;
import com.scoutscore.repositories.CompetitionRepository;
import com.scoutscore.repositories.NotificationRepository;
import com.scoutscore.repositories.SubmissionReviewRepository;
import com.scoutscore.utils.Constants;
import com.scoutscore.utils.FormatUtils;
import com.scoutscore.utils.IntentKeys;
import com.scoutscore.utils.LabelHelper;
import com.scoutscore.utils.UiHelper;
import com.scoutscore.adapters.RankingListBinder;
import com.scoutscore.models.RankingEntry;
import com.scoutscore.repositories.RankingRepository;

import java.util.List;

public class CommissionDashboardActivity extends CommissionTabActivity {

    private TextView tvDashRankingTitle;
    private LinearLayout llTopRanking;
    private TextView tvCompetitionTitle;
    private TextView tvCompetitionStatus;
    private TextView tvNoCompetition;
    private TextView tvProgressPercent;
    private TextView tvNoNotifications;
    private View llCompetitionContent;
    private ProgressBar progressBar;
    private LinearLayout rowTop;
    private LinearLayout rowBottom;
    private LinearLayout llNotifications;

    @Override
    protected int getLayoutResId() {
        return R.layout.activity_commission_dashboard;
    }

    @Override
    protected int getNavItemId() {
        return R.id.nav_home;
    }

    @Override
    protected void onTabCreated(Bundle savedInstanceState) {
        ((TextView) findViewById(R.id.tvHeaderTitle)).setText(R.string.commission_dashboard_title);
        tvCompetitionTitle = findViewById(R.id.tvCompetitionTitle);
        tvCompetitionStatus = findViewById(R.id.tvCompetitionStatus);
        tvNoCompetition = findViewById(R.id.tvNoCompetition);
        tvProgressPercent = findViewById(R.id.tvProgressPercent);
        tvNoNotifications = findViewById(R.id.tvNoNotifications);
        llCompetitionContent = findViewById(R.id.llCompetitionContent);
        progressBar = findViewById(R.id.progressBar);
        rowTop = findViewById(R.id.rowTop);
        rowBottom = findViewById(R.id.rowBottom);
        llNotifications = findViewById(R.id.llNotifications);
        tvDashRankingTitle = findViewById(R.id.tvDashRankingTitle);
        llTopRanking = findViewById(R.id.llTopRanking);
    }

    @Override
    protected void onTabResume() {
        loadData();
    }

    private void loadData() {
        Competition competition = new CompetitionRepository(this).getActiveCompetition();

        if (competition == null) {
            tvCompetitionTitle.setVisibility(View.GONE);
            tvCompetitionStatus.setVisibility(View.GONE);
            llCompetitionContent.setVisibility(View.GONE);
            tvNoCompetition.setVisibility(View.VISIBLE);
        } else {
            tvNoCompetition.setVisibility(View.GONE);
            llCompetitionContent.setVisibility(View.VISIBLE);

            tvCompetitionTitle.setText(competition.getTitle());
            tvCompetitionTitle.setVisibility(View.VISIBLE);
            UiHelper.styleBadge(this, tvCompetitionStatus,
                    LabelHelper.competitionStatus(this, competition.getStatus()),
                    UiHelper.competitionStatusColor(this, competition.getStatus()));
            tvCompetitionStatus.setVisibility(View.VISIBLE);

            CommissionStats stats = new SubmissionReviewRepository(this).getStats(competition.getId());

            rowTop.removeAllViews();
            rowBottom.removeAllViews();
            addStat(rowTop, stats.getPending(), R.string.commission_stat_pending, R.color.status_under_evaluation);
            addStat(rowTop, stats.getValidated(), R.string.commission_stat_validated, R.color.status_validated);
            addStat(rowBottom, stats.getTroops(), R.string.commission_stat_troops, R.color.scout_red);
            addStat(rowBottom, stats.getMandatoryActivities(), R.string.commission_stat_mandatory, R.color.scout_red_dark);
            addStat(rowBottom, stats.getBonusActivities(), R.string.commission_stat_bonus, R.color.scout_brown);

            int percent = stats.getProgressPercent();
            progressBar.setProgress(percent);
            tvProgressPercent.setText(getString(R.string.commission_progress_value, percent));
            // Aperçu du classement : les trois premières troupes
            RankingRepository rankingRepository = new RankingRepository(this);
            tvDashRankingTitle.setText(rankingRepository.isPublished(competition.getId())
                    ? R.string.ranking_title_final : R.string.ranking_title_provisional);
            List<RankingEntry> ranking = rankingRepository.getRanking(competition.getId());
            RankingListBinder.fill(this, llTopRanking,
                    ranking.size() > 3 ? ranking.subList(0, 3) : ranking, -1);
        }

        fillNotifications();
    }

    private void addStat(LinearLayout row, int value, int labelRes, int colorRes) {
        View tile = LayoutInflater.from(this).inflate(R.layout.item_stat, row, false);
        TextView tvValue = tile.findViewById(R.id.tvStatValue);
        tvValue.setText(FormatUtils.number(this, value));
        tvValue.setTextColor(ContextCompat.getColor(this, colorRes));
        ((TextView) tile.findViewById(R.id.tvStatLabel)).setText(labelRes);
        row.addView(tile);
    }

    private void fillNotifications() {
        llNotifications.removeAllViews();
        NotificationRepository repository = new NotificationRepository(this);
        int userId = SessionManager.getUserId(this);
        List<Notification> items = repository.getForUser(userId, 5);
        tvNoNotifications.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);

        LayoutInflater inflater = LayoutInflater.from(this);
        for (Notification n : items) {
            View row = inflater.inflate(R.layout.item_notification, llNotifications, false);

            TextView tvTitle = row.findViewById(R.id.tvNotifTitle);
            tvTitle.setText(LabelHelper.notificationTitle(this, n.getType()));
            tvTitle.setTypeface(null, n.isRead() ? Typeface.NORMAL : Typeface.BOLD);   // non lue : gras

            ((TextView) row.findViewById(R.id.tvNotifMessage)).setText(
                    LabelHelper.notificationMessage(this, n.getType(), repository.getDetailText(n)));
            ((TextView) row.findViewById(R.id.tvNotifDate))
                    .setText(FormatUtils.dateOrDateTime(this, n.getCreatedAt()));

            // Une nouvelle soumission ouvre directement son examen
            if (Constants.NOTIF_SUBMISSION_RECEIVED.equals(n.getType()) && n.getRelatedId() != null) {
                final int submissionId = n.getRelatedId();
                row.setOnClickListener(v -> {
                    Intent intent = new Intent(this, CommissionReviewActivity.class);
                    intent.putExtra(IntentKeys.EXTRA_SUBMISSION_ID, submissionId);
                    startActivity(intent);
                });
            }
            llNotifications.addView(row);
        }

        // Elles ont été affichées : à la prochaine visite elles ne seront plus en gras
        repository.markAllRead(userId);
    }
}