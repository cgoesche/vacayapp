package com.example.vacayapp.UI;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.vacayapp.R;
import com.example.vacayapp.adapters.VacationAdapter;
import com.example.vacayapp.database.Repository;
import com.example.vacayapp.entities.Excursion;
import com.example.vacayapp.entities.Vacation;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import android.util.Log;
import android.widget.TextView;

public class VacationList extends AppCompatActivity {
    private Repository repository;
    private List<Vacation> allVacations;
    private List<Excursion> allExcursions;

    private EditText editDestination;
    private EditText editStartDate;
    private EditText editEndDate;
    private EditText editActivity;
    private final Calendar myCalendarStart = Calendar.getInstance();
    private final Calendar myCalendarEnd = Calendar.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_vacation_list);

        FloatingActionButton fab = findViewById(R.id.floatingActionButton);
        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(VacationList.this, VacationDetails.class);
                startActivity(intent);
            }
        });

        RecyclerView recyclerView = findViewById(R.id.recyclerview);
        repository = new Repository(getApplication());
        allVacations = repository.getmAllVacations();
        allExcursions = repository.getmAllExcursions();
        final VacationAdapter vacationAdapter = new VacationAdapter(this);
        recyclerView.setAdapter(vacationAdapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        vacationAdapter.setVacations(allVacations);

        setupFilters();

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        allVacations = repository.getmAllVacations();
        allExcursions = repository.getmAllExcursions();
        RecyclerView recyclerView = findViewById(R.id.recyclerview);
        VacationAdapter adapter = (VacationAdapter) recyclerView.getAdapter();
        if (adapter != null) {
            adapter.setVacations(allVacations);
        }
        filter();
    }

    private void setupFilters() {
        editDestination = findViewById(R.id.searchDestination);
        editStartDate = findViewById(R.id.searchStartDate);
        editEndDate = findViewById(R.id.searchEndDate);
        editActivity = findViewById(R.id.searchActivity);
        Button clearDatesBtn = findViewById(R.id.clearDatesBtn);

        TextWatcher filterTextWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                filter();
            }
        };

        editDestination.addTextChangedListener(filterTextWatcher);
        editActivity.addTextChangedListener(filterTextWatcher);

        SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy", Locale.US);

        DatePickerDialog.OnDateSetListener startListener = (view, year, month, day) -> {
            myCalendarStart.set(Calendar.YEAR, year);
            myCalendarStart.set(Calendar.MONTH, month);
            myCalendarStart.set(Calendar.DAY_OF_MONTH, day);
            editStartDate.setText(sdf.format(myCalendarStart.getTime()));
            filter();
        };

        editStartDate.setOnClickListener(v -> new DatePickerDialog(VacationList.this, startListener,
                myCalendarStart.get(Calendar.YEAR), myCalendarStart.get(Calendar.MONTH),
                myCalendarStart.get(Calendar.DAY_OF_MONTH)).show());

        DatePickerDialog.OnDateSetListener endListener = (view, year, month, day) -> {
            myCalendarEnd.set(Calendar.YEAR, year);
            myCalendarEnd.set(Calendar.MONTH, month);
            myCalendarEnd.set(Calendar.DAY_OF_MONTH, day);
            editEndDate.setText(sdf.format(myCalendarEnd.getTime()));
            filter();
        };

        editEndDate.setOnClickListener(v -> new DatePickerDialog(VacationList.this, endListener,
                myCalendarEnd.get(Calendar.YEAR), myCalendarEnd.get(Calendar.MONTH),
                myCalendarEnd.get(Calendar.DAY_OF_MONTH)).show());

        clearDatesBtn.setOnClickListener(v -> {
            editStartDate.setText("");
            editEndDate.setText("");
            filter();
        });
    }

    private void filter() {
        if (allVacations == null) return;

        List<ScoredVacation> scoredList = new ArrayList<>();
        String destQuery = editDestination.getText().toString().trim().toLowerCase();
        String startQuery = editStartDate.getText().toString().trim();
        String endQuery = editEndDate.getText().toString().trim();
        String activityQuery = editActivity.getText().toString().trim().toLowerCase();

        SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy", Locale.US);

        for (Vacation vacation : allVacations) {
            int score = 0;
            boolean matches = true;

            // Destination Filter
            if (!destQuery.isEmpty()) {
                String title = vacation.getVacationTitle().toLowerCase();
                String lodging = vacation.getVacationLodging().toLowerCase();

                if (title.contains(destQuery) || lodging.contains(destQuery)) {
                    // Rank title matches higher
                    if (title.equals(destQuery)) score += 100;
                    else if (title.startsWith(destQuery)) score += 80;
                    else if (title.contains(destQuery)) score += 60;

                    if (lodging.contains(destQuery)) score += 30;
                } else {
                    matches = false;
                }
            }

            // Date Filter
            if (matches && (!startQuery.isEmpty() || !endQuery.isEmpty())) {
                try {
                    Date vacStart = sdf.parse(vacation.getStartDate());
                    Date vacEnd = sdf.parse(vacation.getEndDate());

                    if (!startQuery.isEmpty()) {
                        Date filterStart = sdf.parse(startQuery);
                        if (vacEnd != null && vacEnd.before(filterStart)) matches = false;
                    }
                    if (matches && !endQuery.isEmpty()) {
                        Date filterEnd = sdf.parse(endQuery);
                        if (vacStart != null && vacStart.after(filterEnd)) matches = false;
                    }
                    if (matches) score += 10; // Small score for matching date range
                } catch (ParseException e) {
                    Log.e("VacationList", "Error parsing date", e);
                }
            }

            // Activity Filter
            if (matches && !activityQuery.isEmpty()) {
                int activityScore = 0;
                boolean activityMatch = false;
                if (allExcursions != null) {
                    for (Excursion excursion : allExcursions) {
                        if (excursion.getVacationID() == vacation.getVacationID()) {
                            String exTitle = excursion.getExcursionTitle().toLowerCase();
                            if (exTitle.contains(activityQuery)) {
                                activityMatch = true;
                                if (exTitle.equals(activityQuery)) activityScore += 40;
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

        // Sort by score descending
        scoredList.sort((o1, o2) -> Integer.compare(o2.score, o1.score));

        List<Vacation> filteredList = new ArrayList<>();
        for (ScoredVacation sv : scoredList) {
            filteredList.add(sv.vacation);
        }

        RecyclerView recyclerView = findViewById(R.id.recyclerview);
        VacationAdapter adapter = (VacationAdapter) recyclerView.getAdapter();
        TextView noResults = findViewById(R.id.noResultsText);

        if (adapter != null) {
            adapter.setVacations(filteredList);
        }

        if (filteredList.isEmpty() && (!destQuery.isEmpty() || !startQuery.isEmpty() || !endQuery.isEmpty() || !activityQuery.isEmpty())) {
            noResults.setVisibility(View.VISIBLE);
        } else {
            noResults.setVisibility(View.GONE);
        }
    }

    private static class ScoredVacation {
        Vacation vacation;
        int score;

        ScoredVacation(Vacation vacation, int score) {
            this.vacation = vacation;
            this.score = score;
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_vacation_list, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.sample) {
            repository = new Repository(getApplication());
            // Insert Vacations
            Vacation vacation = new Vacation(0, "Cruise", "Carnival", "01/01/2025", "01/07/2025");
            repository.insert(vacation);
            vacation = new Vacation(0, "Resort", "Sandals", "02/01/2025", "02/07/2025");
            repository.insert(vacation);

            return true;
        }
        if (item.getItemId() == android.R.id.home) {
            this.finish();
            return true;
        }
        return true;
    }
}