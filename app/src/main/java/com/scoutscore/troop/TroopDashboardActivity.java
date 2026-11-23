package com.scoutscore.troop;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.content.Intent;

import com.scoutscore.models.RankingEntry;
import com.scoutscore.repositories.RankingRepository;
import com.scoutscore.R;
import com.scoutscore.auth.SessionManager;
import com.scoutscore.models.Competition;
import com.scoutscore.models.Notification;
import com.scoutscore.models.SubmissionSummary;
import com.scoutscore.models.Troop;
import com.scoutscore.repositories.CompetitionRepository;
import com.scoutscore.repositories.NotificationRepository;
import com.scoutscore.repositories.SubmissionRepository;
import com.scoutscore.repositories.TroopRepository;
import com.scoutscore.utils.Constants;
import com.scoutscore.utils.FormatUtils;
import com.scoutscore.utils.LabelHelper;
import com.scoutscore.utils.UiHelper;

import java.util.List;

public class TroopDashboardActivity extends TroopTabActivity {

    private TextView tvRankPosition;
    private View cardRanking;
    private TextView tvWelcome;
    private TextView tvCompetitionTitle;
    private TextView tvCompetitionStatus;
    private TextView tvNoCompetition;
    private TextView tvPoints;
    private TextView tvDone;
    private TextView tvPending;
    private TextView tvNoHistory;
    private TextView tvNoNotifications;
    private View llCompetitionContent;
    private LinearLayout llHistory;
    private LinearLayout llNotifications;

    @Override
    protected int getLayoutResId() {
        return R.layout.activity_troop_dashboard;
    }

    @Override
    protected int getNavItemId() {
        return R.id.nav_home;
    }

    @Override
    protected void onTabCreated(Bundle savedInstanceState) {
        tvWelcome = findViewById(R.id.tvWelcome);
        tvCompetitionTitle = findViewById(R.id.tvCompetitionTitle);
        tvCompetitionStatus = findViewById(R.id.tvCompetitionStatus);
        tvNoCompetition = findViewById(R.id.tvNoCompetition);
        tvPoints = findViewById(R.id.tvPoints);
        tvDone = findViewById(R.id.tvDone);
        tvPending = findViewById(R.id.tvPending);
        tvNoHistory = findViewById(R.id.tvNoHistory);
        tvNoNotifications = findViewById(R.id.tvNoNotifications);
        llCompetitionContent = findViewById(R.id.llCompetitionContent);
        llHistory = findViewById(R.id.llHistory);
        llNotifications = findViewById(R.id.llNotifications);
        tvRankPosition = findViewById(R.id.tvRankPosition);
        cardRanking = findViewById(R.id.cardRanking);
    }

    @Override
    protected void onTabResume() {
        loadData();
    }

    private void loadData() {
        int troopId = getCurrentTroopId();

        Troop troop = new TroopRepository(this).getById(troopId);
        tvWelcome.setText(troop == null ? "" :
                getString(R.string.troop_dashboard_welcome, troop.getName()));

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

            SubmissionRepository submissions = new SubmissionRepository(this);
            int competitionId = competition.getId();
            tvPoints.setText(FormatUtils.points(this,
                    submissions.getValidatedTotal(troopId, competitionId)));
            tvDone.setText(String.valueOf(
                    submissions.countByStatus(troopId, competitionId, Constants.STATUS_VALIDATED)));
            tvPending.setText(String.valueOf(submissions.countPending(troopId, competitionId)));
            // Position dans le classement (provisoire ou final)
            List<RankingEntry> ranking = new RankingRepository(this).getRanking(competitionId);
            int position = 0;
            for (RankingEntry e : ranking) {
                if (e.getTroopId() == troopId) {
                    position = e.getRankPosition();
                    break;
                }
            }
            tvRankPosition.setText(position == 0
                    ? getString(R.string.troop_dashboard_ranking_none)
                    : getString(R.string.troop_dashboard_ranking_position, position, ranking.size()));
            cardRanking.setOnClickListener(v ->
                    startActivity(new Intent(this, TroopRankingActivity.class)));

            fillHistory(submissions.getSummariesByTroop(troopId, competitionId, 5));
        }

        fillNotifications();
    }

    private void fillHistory(List<SubmissionSummary> items) {
        llHistory.removeAllViews();
        tvNoHistory.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);

        LayoutInflater inflater = LayoutInflater.from(this);
        for (SubmissionSummary s : items) {
            View row = inflater.inflate(R.layout.item_troop_history, llHistory, false);

            ((TextView) row.findViewById(R.id.tvHistoryTitle)).setText(s.getActivityTitle());
            ((TextView) row.findViewById(R.id.tvHistoryDate))
                    .setText(FormatUtils.dateOrDateTime(this, s.getDate()));
            UiHelper.styleBadge(this, row.findViewById(R.id.tvHistoryStatus),
                    LabelHelper.submissionStatus(this, s.getStatus()),
                    LabelHelper.statusColor(this, s.getStatus()));

            TextView tvPointsRow = row.findViewById(R.id.tvHistoryPoints);
            if (s.getPoints() != null) {
                tvPointsRow.setText(FormatUtils.points(this, s.getPoints()));
                tvPointsRow.setVisibility(View.VISIBLE);
            } else {
                tvPointsRow.setVisibility(View.GONE);
            }
            llHistory.addView(row);
        }
    }

    private void fillNotifications() {
        llNotifications.removeAllViews();
        NotificationRepository repository = new NotificationRepository(this);
        List<Notification> items =
                repository.getForUser(SessionManager.getUserId(this), 3);
        tvNoNotifications.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);

        LayoutInflater inflater = LayoutInflater.from(this);
        for (Notification n : items) {
            View row = inflater.inflate(R.layout.item_notification, llNotifications, false);

            TextView tvTitle = row.findViewById(R.id.tvNotifTitle);
            tvTitle.setText(LabelHelper.notificationTitle(this, n.getType()));
            // Une notification non lue est affichée en gras (sinon texte normal)
            tvTitle.setTypeface(null, n.isRead()
                    ? android.graphics.Typeface.NORMAL : android.graphics.Typeface.BOLD);

            ((TextView) row.findViewById(R.id.tvNotifMessage)).setText(
                    LabelHelper.notificationMessage(this, n.getType(),
                            repository.getDetailText(n)));
            ((TextView) row.findViewById(R.id.tvNotifDate))
                    .setText(FormatUtils.dateOrDateTime(this, n.getCreatedAt()));
            llNotifications.addView(row);
            // Le classement final publié s'ouvre d'un appui sur sa notification
            if (Constants.NOTIF_RANKING_PUBLISHED.equals(n.getType())) {
                row.setOnClickListener(v ->
                        startActivity(new Intent(this, TroopRankingActivity.class)));
            }
        }
    }
}