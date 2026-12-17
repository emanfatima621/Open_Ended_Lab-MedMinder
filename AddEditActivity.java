package com.eman.medminder;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.eman.medminder.databinding.ActivityAddBinding;
import com.google.android.material.timepicker.MaterialTimePicker;
import com.google.android.material.timepicker.TimeFormat;

public class AddEditActivity extends AppCompatActivity {
    private ActivityAddBinding b;
    private MedicineDao dao;
    private int editId = -1;
    private int hour = 8, minute = 0;
    private long lastTaken = 0L;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityAddBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());
        setSupportActionBar(b.toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        dao = AppDatabase.get(this).medicineDao();

        editId = getIntent().getIntExtra("id", -1);
        if (editId != -1) {
            if (getSupportActionBar() != null) getSupportActionBar().setTitle("Edit medicine");
            AppDatabase.EXECUTOR.execute(() -> {
                Medicine m = dao.getById(editId);
                if (m == null) return;
                runOnUiThread(() -> {
                    b.etName.setText(m.name);
                    b.etDose.setText(m.dosage);
                    b.etNotes.setText(m.notes);
                    hour = m.hour; minute = m.minute; lastTaken = m.lastTaken;
                    showTime();
                });
            });
        }
        showTime();

        b.btnTime.setOnClickListener(v -> {
            MaterialTimePicker picker = new MaterialTimePicker.Builder()
                    .setTimeFormat(TimeFormat.CLOCK_24H)
                    .setHour(hour).setMinute(minute)
                    .setTitleText("Reminder time").build();
            picker.addOnPositiveButtonClickListener(x -> {
                hour = picker.getHour();
                minute = picker.getMinute();
                showTime();
            });
            picker.show(getSupportFragmentManager(), "time");
        });

        b.btnSave.setOnClickListener(v -> save());
    }

    private void showTime() {
        b.btnTime.setText("Reminder time: " + String.format("%02d:%02d", hour, minute));
    }

    private void save() {
        String name = String.valueOf(b.etName.getText()).trim();
        String dose = String.valueOf(b.etDose.getText()).trim();
        String notes = String.valueOf(b.etNotes.getText()).trim();
        b.tilName.setError(name.isEmpty() ? "Name required" : null);
        b.tilDose.setError(dose.isEmpty() ? "Dosage required" : null);
        if (name.isEmpty() || dose.isEmpty()) return;

        AppDatabase.EXECUTOR.execute(() -> {
            Medicine m = new Medicine(editId == -1 ? 0 : editId, new SessionManager(this).getUserId(), name, dose,
                    hour, minute, notes, lastTaken);
            int id;
            if (editId == -1) {
                id = (int) dao.insert(m);
            } else {
                dao.update(m);
                id = editId;
            }
            ReminderScheduler.schedule(this, m.withId(id));
            runOnUiThread(() -> {
                Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show();
                finish();
            });
        });
    }

    @Override
    public boolean onSupportNavigateUp() { finish(); return true; }
}
