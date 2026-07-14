package com.example.vacayapp.UI;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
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

import java.util.ArrayList;
import java.util.List;

public class VacationList extends AppCompatActivity {
    private Repository repository;
    private List<Vacation> allVacations;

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
        final VacationAdapter vacationAdapter = new VacationAdapter(this);
        recyclerView.setAdapter(vacationAdapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        vacationAdapter.setVacations(allVacations);

        SearchView searchView = findViewById(R.id.searchView);
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filter(newText);
                return true;
            }
        });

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
        RecyclerView recyclerView = findViewById(R.id.recyclerview);
        VacationAdapter adapter = (VacationAdapter) recyclerView.getAdapter();
        if (adapter != null) {
            adapter.setVacations(allVacations);
        }
        SearchView searchView = findViewById(R.id.searchView);
        if (searchView != null && !searchView.getQuery().toString().isEmpty()) {
            filter(searchView.getQuery().toString());
        }
    }

    private void filter(String text) {
        List<Vacation> filteredList = new ArrayList<>();
        if (allVacations != null) {
            for (Vacation vacation : allVacations) {
                if (vacation.getVacationTitle().toLowerCase().contains(text.toLowerCase())) {
                    filteredList.add(vacation);
                }
            }
        }
        RecyclerView recyclerView = findViewById(R.id.recyclerview);
        VacationAdapter adapter = (VacationAdapter) recyclerView.getAdapter();
        if (adapter != null) {
            adapter.setVacations(filteredList);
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