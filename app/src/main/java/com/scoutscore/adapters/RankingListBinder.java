package com.scoutscore.adapters;

import android.app.Activity;
import android.content.Context;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.google.android.material.card.MaterialCardView;
import com.scoutscore.R;
import com.scoutscore.models.Competition;
import com.scoutscore.models.RankingEntry;
import com.scoutscore.repositories.CompetitionRepository;
import com.scoutscore.repositories.RankingRepository;
import com.scoutscore.utils.FormatUtils;
import com.scoutscore.utils.UiHelper;

import java.util.ArrayList;
import java.util.List;

// Affiche un classement : utilisé par la troupe ET la commission, pour un rendu identique
public final class RankingListBinder {

    private RankingListBinder() {
    }

    // Remplit une liste de lignes ; highlightTroopId = troupe à mettre en évidence (-1 : aucune)
    public static void fill(Context context, LinearLayout container, List<RankingEntry> entries,
                            int highlightTroopId) {
        container.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(context);

        for (RankingEntry entry : entries) {
            View row = inflater.inflate(R.layout.item_ranking, container, false);

            // Podium : seulement si la troupe a au moins un point
            boolean podium = entry.isPodium() && entry.getTotalScore() > 0;
            UiHelper.styleRankBadge(context, row.findViewById(R.id.tvRankPos),
                    entry.getRankPosition(), podium);

            TextView tvTroop = row.findViewById(R.id.tvRankTroop);
            tvTroop.setText(entry.getTroopName());
            ((TextView) row.findViewById(R.id.tvRankScore))
                    .setText(FormatUtils.points(context, entry.getTotalScore()));

            // Sa propre troupe : fond rose, texte en gras et mention écrite (jamais la couleur seule)
            boolean mine = entry.getTroopId() == highlightTroopId;
            View tvYou = row.findViewById(R.id.tvRankYou);
            tvYou.setVisibility(mine ? View.VISIBLE : View.GONE);
            if (mine) {
                tvTroop.setTypeface(null, Typeface.BOLD);
                ((MaterialCardView) row).setCardBackgroundColor(
                        ContextCompat.getColor(context, R.color.scout_pink_light));
            }
            container.addView(row);
        }
    }

    // Remplit tout l'écran de classement : choix de l'édition, titre, badge, note, liste
    public static void bindScreen(Activity activity, int highlightTroopId) {
        Spinner spEdition = activity.findViewById(R.id.spRankingEdition);
        TextView tvCompetition = activity.findViewById(R.id.tvRankingCompetition);
        TextView tvStatus = activity.findViewById(R.id.tvRankingStatus);
        TextView tvNote = activity.findViewById(R.id.tvRankingNote);
        TextView tvEmpty = activity.findViewById(R.id.tvRankingEmpty);
        LinearLayout llRanking = activity.findViewById(R.id.llRanking);

        List<Competition> editions = new CompetitionRepository(activity).getRankingEditions();
        if (editions.isEmpty()) {
            spEdition.setVisibility(View.GONE);
            tvCompetition.setVisibility(View.GONE);
            tvStatus.setVisibility(View.GONE);
            tvNote.setVisibility(View.GONE);
            llRanking.removeAllViews();
            tvEmpty.setText(R.string.ranking_no_competition);
            tvEmpty.setVisibility(View.VISIBLE);
            return;
        }

        // Liste déroulante des éditions (visible seulement s'il y en a plusieurs)
        List<String> labels = new ArrayList<>();
        for (Competition e : editions) {
            labels.add(e.getTitle());
        }
        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(activity, android.R.layout.simple_spinner_item, labels);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spEdition.setOnItemSelectedListener(null);
        spEdition.setAdapter(adapter);
        spEdition.setSelection(0, false);
        spEdition.setVisibility(editions.size() > 1 ? View.VISIBLE : View.GONE);
        spEdition.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                showEdition(activity, editions.get(position), highlightTroopId);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        showEdition(activity, editions.get(0), highlightTroopId);
    }

    private static void showEdition(Activity activity, Competition competition, int highlightTroopId) {
        TextView tvCompetition = activity.findViewById(R.id.tvRankingCompetition);
        TextView tvStatus = activity.findViewById(R.id.tvRankingStatus);
        TextView tvNote = activity.findViewById(R.id.tvRankingNote);
        TextView tvEmpty = activity.findViewById(R.id.tvRankingEmpty);
        LinearLayout llRanking = activity.findViewById(R.id.llRanking);

        RankingRepository repository = new RankingRepository(activity);
        boolean published = repository.isPublished(competition.getId());

        tvCompetition.setText(competition.getTitle());
        tvCompetition.setVisibility(View.VISIBLE);
        UiHelper.styleBadge(activity, tvStatus,
                activity.getString(published ? R.string.ranking_final : R.string.ranking_provisional),
                ContextCompat.getColor(activity,
                        published ? R.color.status_validated : R.color.status_under_evaluation));
        tvStatus.setVisibility(View.VISIBLE);
        tvNote.setText(published ? R.string.ranking_note_final : R.string.ranking_note_provisional);
        tvNote.setVisibility(View.VISIBLE);

        List<RankingEntry> entries = repository.getRanking(competition.getId());
        tvEmpty.setText(R.string.ranking_empty);
        tvEmpty.setVisibility(entries.isEmpty() ? View.VISIBLE : View.GONE);
        fill(activity, llRanking, entries, highlightTroopId);
    }
}