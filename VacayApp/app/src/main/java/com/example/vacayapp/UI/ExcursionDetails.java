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
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.vacayapp.R;
import com.example.vacayapp.database.Repository;
import com.example.vacayapp.entities.Excursion;
import com.example.vacayapp.util.MyReceiver;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class ExcursionDetails extends AppCompatActivity {

    private Repository repository;
    private int excursionID;
    private String excursionTitle;
    private String excursionDate;
    private int vacationID;
    private String vacationStart;
    private String vacationEnd;

    private EditText editTitle;
    private EditText editDate;

    DatePickerDialog.OnDateSetListener dateListener;
    final Calendar myCalendar = Calendar.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_excursion_details);
        repository = new Repository(getApplication());

        getIntentExtras();

        editTitle = findViewById(R.id.excursionNameEdit);
        editDate = findViewById(R.id.excursionDateEdit);

        if (excursionTitle != null) editTitle.setText(excursionTitle);
        if (excursionDate != null) editDate.setText(excursionDate);

        String myFormat = "MM/dd/yyyy";
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.US);

        dateListener = (view, year, monthOfYear, dayOfMonth) -> {
            myCalendar.set(Calendar.YEAR, year);
            myCalendar.set(Calendar.MONTH, monthOfYear);
            myCalendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            editDate.setText(sdf.format(myCalendar.getTime()));
        };

        editDate.setOnClickListener(v -> new DatePickerDialog(ExcursionDetails.this, dateListener,
                myCalendar.get(Calendar.YEAR), myCalendar.get(Calendar.MONTH),
                myCalendar.get(Calendar.DAY_OF_MONTH)).show());

        Button saveBtn = findViewById(R.id.saveExcursionBtn);
        saveBtn.setOnClickListener(v -> saveExcursion());

        Button deleteBtn = findViewById(R.id.deleteExcursionBtn);
        deleteBtn.setOnClickListener(v -> deleteExcursion());

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void getIntentExtras() {
        excursionID = getIntent().getIntExtra("excursionID", -1);
        excursionTitle = getIntent().getStringExtra("excursionTitle");
        excursionDate = getIntent().getStringExtra("excursionDate");
        vacationID = getIntent().getIntExtra("vacationId", -1);
        if (vacationID == -1) vacationID = getIntent().getIntExtra("vacationID", -1);

        vacationStart = getIntent().getStringExtra("vacationStart");
        vacationEnd = getIntent().getStringExtra("vacationEnd");
    }

    private void saveExcursion() {
        String title = editTitle.getText().toString();
        String date = editDate.getText().toString();

        if (title.isEmpty() || date.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_LONG).show();
            return;
        }

        if (!validateExcursionDate(date)) {
            return;
        }

        if (excursionID == -1) {
            Excursion excursion = new Excursion(0, title, vacationID, date);
            repository.insert(excursion);
        } else {
            Excursion excursion = new Excursion(excursionID, title, vacationID, date);
            repository.update(excursion);
        }
        this.finish();
    }

    private boolean validateExcursionDate(String date) {
        if (vacationStart == null || vacationEnd == null || vacationStart.isEmpty() || vacationEnd.isEmpty()) {
            return true;
        }

        SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy", Locale.US);
        try {
            Date excursionDateObj = sdf.parse(date);
            Date startVacationObj = sdf.parse(vacationStart);
            Date endVacationObj = sdf.parse(vacationEnd);

            if (excursionDateObj.before(startVacationObj) || excursionDateObj.after(endVacationObj)) {
                Toast.makeText(this, "Excursion date must be within vacation dates", Toast.LENGTH_LONG).show();
                return false;
            }
        } catch (ParseException e) {
            Toast.makeText(this, "Invalid date format", Toast.LENGTH_LONG).show();
            return false;
        }
        return true;
    }

    private void deleteExcursion() {
        if (excursionID != -1) {
            Excursion excursion = new Excursion(excursionID, excursionTitle, vacationID, excursionDate);
            repository.delete(excursion);
            this.finish();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_excursion_details, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.excursionAlert) {
            return setupAlert();
        }
        if (item.getItemId() == android.R.id.home) {
            this.finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private boolean setupAlert() {
        String title = editTitle.getText().toString();
        String dateStr = editDate.getText().toString();
        SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy", Locale.US);

        if (title.isEmpty()) {
            Toast.makeText(this, "Please define a excursion title first", Toast.LENGTH_SHORT).show();
            return true;
        }

        if (dateStr.isEmpty()) {
            Toast.makeText(this, "Please select a date first", Toast.LENGTH_SHORT).show();
            return true;
        }

        Date myDate = null;
        try {
            myDate = sdf.parse(dateStr);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        Long trigger = myDate.getTime();
        Intent intent = new Intent(ExcursionDetails.this, MyReceiver.class);
        intent.putExtra("key", editTitle.getText().toString() + " excursion is today!");
        PendingIntent sender = PendingIntent.getBroadcast(ExcursionDetails.this, (int) System.currentTimeMillis(), intent, PendingIntent.FLAG_IMMUTABLE);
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
}
