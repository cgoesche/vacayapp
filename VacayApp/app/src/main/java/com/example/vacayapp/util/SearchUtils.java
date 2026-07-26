package com.example.vacayapp.util;

import com.example.vacayapp.entities.Excursion;
import com.example.vacayapp.entities.Vacation;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class SearchUtils {

    public static List<Vacation> filterVacations(
            List<Vacation> allVacations,
            List<Excursion> allExcursions,
            String destQuery,
            String startQuery,
            String endQuery,
            String activityQuery) {

        if (allVacations == null) return new ArrayList<>();

        List<ScoredVacation> scoredList = new ArrayList<>();
        String destNorm = destQuery.trim().toLowerCase();
        String activityNorm = activityQuery.trim().toLowerCase();

        SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy", Locale.US);

        for (Vacation vacation : allVacations) {
            int score = 0;
            boolean matches = true;

            // Destination Filter
            if (!destNorm.isEmpty()) {
                String title = vacation.getVacationTitle().toLowerCase();
                String lodging = vacation.getVacationLodging().toLowerCase();

                if (title.contains(destNorm) || lodging.contains(destNorm)) {
                    if (title.equals(destNorm)) score += 150;
                    else if (title.startsWith(destNorm)) score += 80;
                    else if (title.contains(destNorm)) score += 60;
                    if (lodging.contains(destNorm)) score += 30;
                } else {
                    matches = false;
                }
            }

            // Date Filter
            if (matches && (!startQuery.isEmpty() || !endQuery.isEmpty())) {
                try {
                    Date vacStart = sdf.parse(vacation.getStartDate());
                    Date vacEnd = sdf.parse(vacation.getEndDate());

                    if (!startQuery.trim().isEmpty()) {
                        Date filterStart = sdf.parse(startQuery.trim());
                        if (vacEnd != null && vacEnd.before(filterStart)) matches = false;
                    }
                    if (matches && !endQuery.trim().isEmpty()) {
                        Date filterEnd = sdf.parse(endQuery.trim());
                        if (vacStart != null && vacStart.after(filterEnd)) matches = false;
                    }
                    if (matches) score += 10;
                } catch (ParseException e) {
                    // In a real app, use a logger. For unit tests, we'll keep it simple.
                }
            }

            // Activity Filter
            if (matches && !activityNorm.isEmpty()) {
                int activityScore = 0;
                boolean activityMatch = false;
                if (allExcursions != null && !allExcursions.isEmpty()) {
                    for (Excursion excursion : allExcursions) {
                        if (excursion.getVacationID() == vacation.getVacationID()) {
                            String exTitle = excursion.getExcursionTitle().toLowerCase();
                            if (exTitle.contains(activityNorm)) {
                                activityMatch = true;
                                if (exTitle.equals(activityNorm)) activityScore += 40;
                                else activityScore += 20;
                            }
                        }
                    }
                }
                
                if (!activityMatch) {
                    matches = false;
                } else {
                    score += activityScore;
                }
            }

            if (matches) {
                scoredList.add(new ScoredVacation(vacation, score));
            }
        }

        scoredList.sort((o1, o2) -> Integer.compare(o2.score, o1.score));

        List<Vacation> filteredList = new ArrayList<>();
        for (ScoredVacation sv : scoredList) {
            filteredList.add(sv.vacation);
        }
        return filteredList;
    }

    private static class ScoredVacation {
        Vacation vacation;
        int score;

        ScoredVacation(Vacation vacation, int score) {
            this.vacation = vacation;
            this.score = score;
        }
    }
}
