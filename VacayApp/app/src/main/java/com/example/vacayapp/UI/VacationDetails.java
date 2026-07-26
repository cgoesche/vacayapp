package com.example.vacayapp.UI;

import android.app.AlarmManager;
import android.app.DatePickerDialog;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.vacayapp.R;
import com.example.vacayapp.adapters.ExcursionAdapter;
import com.example.vacayapp.adapters.VacationAdapter;
import com.example.vacayapp.database.Repository;
import com.example.vacayapp.entities.Excursion;
import com.example.vacayapp.entities.Vacation;
import com.example.vacayapp.util.MyReceiver;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class VacationDetails extends AppCompatActivity {

    private Repository repository;
    int vacationID;
    String vacationName;
    String hotelName;
    String startDate;
    String endDate;

    DatePickerDialog.OnDateSetListener startDateListener;
    DatePickerDialog.OnDateSetListener endDateListener;
    final Calendar myCalendarStart = Calendar.getInstance();
    final Calendar myCalendarEnd = Calendar.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_vacation_details);

        vacationID = getIntent().getIntExtra("vacationId", -1);
        vacationName = getIntent().getStringExtra("vacationName");
        hotelName = getIntent().getStringExtra("hotelName");
        startDate = getIntent().getStringExtra("startdate");
        endDate = getIntent().getStringExtra("enddate");

        EditText editVacationName = findViewById(R.id.vacationNameEdit);
        EditText editHotelName = findViewById(R.id.hotelNameEdit);
        TextView viewStartDate = findViewById(R.id.startDateView);
        TextView viewEndDate = findViewById(R.id.endDateView);

        if (vacationName != null) editVacationName.setText(vacationName);
        if (hotelName != null) editHotelName.setText(hotelName);
        if (startDate != null) viewStartDate.setText(startDate);
        if (endDate != null) viewEndDate.setText(endDate);

        setupDatePickers(viewStartDate, viewEndDate);
        setupActionButtons();
        setupRecyclerView();

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_vacation_details, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.shareVacation) {
            shareVacationDetails();
            return true;
        }

        if (item.getItemId() == R.id.startAlert || item.getItemId() == R.id.endAlert) {
            return setupAlert(item);
        }
        if (item.getItemId() == android.R.id.home) {
            this.finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private boolean setupAlert(MenuItem item) {
        EditText editVacationName = findViewById(R.id.vacationNameEdit);
        TextView viewStartDate = findViewById(R.id.startDateView);
        TextView viewEndDate = findViewById(R.id.endDateView);
        String name = editVacationName.getText().toString();
        String dateStr = (item.getItemId() == R.id.startAlert) ? viewStartDate.getText().toString() : viewEndDate.getText().toString();
        String type = (item.getItemId() == R.id.startAlert) ? "starting" : "ending";

        if (name.isEmpty()) {
            Toast.makeText(this, "Please define a vacation name first", Toast.LENGTH_SHORT).show();
            return true;
        }

        if (dateStr.isEmpty()) {
            Toast.makeText(this, "Please select a date first", Toast.LENGTH_SHORT).show();
            return true;
        }

        SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy", Locale.US);
        Date myDate = null;
        try {
            myDate = sdf.parse(dateStr);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        Long trigger = myDate.getTime();
        Intent intent = new Intent(VacationDetails.this, MyReceiver.class);
        intent.putExtra("key", name + " is " + type);
        PendingIntent sender = PendingIntent.getBroadcast(VacationDetails.this, (int) System.currentTimeMillis(), intent, PendingIntent.FLAG_IMMUTABLE);
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);

        try {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, sender);
            Toast.makeText(this, "Alert set for " + dateStr, Toast.LENGTH_SHORT).show();
        } catch (SecurityException e) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, sender);
            Toast.makeText(this, "Alert scheduled for " + dateStr, Toast.LENGTH_SHORT).show();
        }
        return true;
    }

    private void shareVacationDetails() {
        StringBuilder shareBody = new StringBuilder();
        shareBody.append("Vacation Details:\n");
        shareBody.append("Title: ").append(vacationName).append("\n");
        shareBody.append("Lodging: ").append(hotelName).append("\n");
        shareBody.append("Dates: ").append(startDate).append(" - ").append(endDate).append("\n\n");
        shareBody.append("Excursions:\n");

        List<Excursion> allExcursions = repository.getmAllExcursions();
        boolean hasExcursions = false;
        if (allExcursions != null) {
            for (Excursion excursion : allExcursions) {
                if (excursion.getVacationID() == vacationID) {
                    shareBody.append("- ").append(excursion.getExcursionTitle())
                            .append(" on ").append(excursion.getExcursionDate()).append("\n");
                    hasExcursions = true;
                }
            }
        }
        if (!hasExcursions) {
            shareBody.append("No excursions planned.");
        }

        Intent sendIntent = new Intent();
        sendIntent.setAction(Intent.ACTION_SEND);
        sendIntent.putExtra(Intent.EXTRA_TEXT, shareBody.toString());
        sendIntent.putExtra(Intent.EXTRA_SUBJECT, "My Vacation Plans: " + vacationName);
        sendIntent.setType("text/plain");

        Intent shareIntent = Intent.createChooser(sendIntent, "Share Vacation Details via:");
        startActivity(shareIntent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateExcursionList();
    }

    private void updateExcursionList() {
        List<Excursion> filteredExcursions = new ArrayList<>();
        if (vacationID != -1) {
            List<Excursion> allExcursions = repository.getmAllExcursions();
            if (allExcursions != null) {
                for (Excursion p : allExcursions) {
                    if (p.getVacationID() == vacationID) filteredExcursions.add(p);
                }
            }
        }
        RecyclerView recyclerView = findViewById(R.id.recyclerview);
        ExcursionAdapter adapter = (ExcursionAdapter) recyclerView.getAdapter();
        if (adapter != null) {
            adapter.setExcursions(filteredExcursions);
        }
    }

    private void setupDatePickers(TextView viewStartDate, TextView viewEndDate) {
        String myFormat = "MM/dd/yyyy";
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.US);

        startDateListener = (view, year, monthOfYear, dayOfMonth) -> {
            myCalendarStart.set(Calendar.YEAR, year);
            myCalendarStart.set(Calendar.MONTH, monthOfYear);
            myCalendarStart.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            viewStartDate.setText(sdf.format(myCalendarStart.getTime()));
        };

        viewStartDate.setOnClickListener(v -> new DatePickerDialog(VacationDetails.this,
                                                    startDateListener, myCalendarStart
                .get(Calendar.YEAR), myCalendarStart.get(Calendar.MONTH),
                myCalendarStart.get(Calendar.DAY_OF_MONTH)).show());

        endDateListener = (view, year, monthOfYear, dayOfMonth) -> {
            myCalendarEnd.set(Calendar.YEAR, year);
            myCalendarEnd.set(Calendar.MONTH, monthOfYear);
            myCalendarEnd.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            viewEndDate.setText(sdf.format(myCalendarEnd.getTime()));
        };

        viewEndDate.setOnClickListener(v -> new DatePickerDialog(VacationDetails.this,
                                                    endDateListener, myCalendarEnd
                .get(Calendar.YEAR), myCalendarEnd.get(Calendar.MONTH),
                myCalendarEnd.get(Calendar.DAY_OF_MONTH)).show());
    }

    private void setupRecyclerView() {
        RecyclerView recyclerView = findViewById(R.id.recyclerview);
        repository = new Repository(getApplication());
        final ExcursionAdapter excursionAdapter = new ExcursionAdapter(this);
        recyclerView.setAdapter(excursionAdapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        updateExcursionList();
    }

    private void setupActionButtons() {
        Button saveButton = findViewById(R.id.saveButton);
        saveButton.setOnClickListener(v -> saveVacation());

        Button removeButton = findViewById(R.id.removeButton);
        removeButton.setOnClickListener(v -> deleteVacation());

        Button excurBtn = findViewById(R.id.excursionButton);
        excurBtn.setOnClickListener(v -> startExcursionDetailsAct());
    }

    private void saveVacation() {
        EditText editVacationName = findViewById(R.id.vacationNameEdit);
        EditText editHotelName = findViewById(R.id.hotelNameEdit);
        TextView viewStartDate = findViewById(R.id.startDateView);
        TextView viewEndDate = findViewById(R.id.endDateView);

        String name = editVacationName.getText().toString();
        String hotel = editHotelName.getText().toString();
        String start = viewStartDate.getText().toString();
        String end = viewEndDate.getText().toString();

        if (!validateInput(name, hotel, start, end)) {
            return;
        }

        if (vacationID == -1) {
            // New Vacation
            Vacation vacation = new Vacation(0, name, hotel, start, end);
            repository.insert(vacation);
            this.finish(); 
        } else {
            // Update Existing
            Vacation vacation = new Vacation(vacationID, name, hotel, start, end);
            repository.update(vacation);
            this.finish();
        }
    }

    public boolean validateInput(String name, String hotel, String start, String end) {
        if (name.isEmpty() || hotel.isEmpty() || start.isEmpty() || end.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_LONG).show();
            return false;
        }

        if (!name.matches("[a-zA-Z ]+")) {
            Toast.makeText(this, "Vacation name can only contain letters and spaces",
                    Toast.LENGTH_LONG).show();
            return false;
        }

        if (!hotel.matches("[a-zA-Z ]+")) {
            Toast.makeText(this, "Hotel name can only contain letters and spaces",
                    Toast.LENGTH_LONG).show();
            return false;
        }

        if (!validateDates(start, end)) {
            return false;
        }
        return true;
    }
    private boolean validateDates(String start, String end) {
        SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy", Locale.US);
        try {
            Date startDateObj = sdf.parse(start);
            Date endDateObj = sdf.parse(end);
            Date today = new Date();

            Calendar cal = Calendar.getInstance();
            cal.setTime(today);
            cal.set(Calendar.HOUR_OF_DAY, 0);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);
            today = cal.getTime();

            if (startDateObj.before(today)) {
                Toast.makeText(this, "Start date cannot be in the past",
                        Toast.LENGTH_LONG).show();
                return false;
            }
            if (endDateObj.before(startDateObj)) {
                Toast.makeText(this, "End date cannot be before start date",
                        Toast.LENGTH_LONG).show();
                return false;
            }
        } catch (ParseException e) {
            Toast.makeText(this, "Please select valid dates", Toast.LENGTH_LONG).show();
            return false;
        }
        return true;
    }

    private void deleteVacation() {
        if (vacationID != -1) {
            int numExcursions = 0;
            for (Excursion excursion : repository.getmAllExcursions()) {
                if (excursion.getVacationID() == vacationID) numExcursions++;
            }

            if (numExcursions == 0) {
                Vacation vacation = new Vacation(vacationID, vacationName, hotelName, startDate, endDate);
                repository.delete(vacation);
                Toast.makeText(this, "Vacation deleted", Toast.LENGTH_SHORT).show();
                this.finish();
            } else {
                Toast.makeText(this, "Cannot delete vacation with associated excursions",
                                    Toast.LENGTH_LONG).show();
            }
        }
    }

    private void startExcursionDetailsAct() {
        if (vacationID == -1) {
            Toast.makeText(this, "Please save the vacation before adding excursions", Toast.LENGTH_LONG).show();
            return;
        }
        TextView viewStartDate = findViewById(R.id.startDateView);
        TextView viewEndDate = findViewById(R.id.endDateView);
        Intent intent = new Intent(VacationDetails.this, ExcursionDetails.class);
        intent.putExtra("vacationId", vacationID);
        intent.putExtra("vacationStart", viewStartDate.getText().toString());
        intent.putExtra("vacationEnd", viewEndDate.getText().toString());
        startActivity(intent);
    }
}