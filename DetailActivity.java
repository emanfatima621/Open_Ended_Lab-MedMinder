package com.eman.medminder;

import android.content.Intent;
import android.os.Bundle;
import android.text.format.DateUtils;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.eman.medminder.databinding.ActivityDetailBinding;

public class DetailActivity extends AppCompatActivity {
    private ActivityDetailBinding b;
    private MedicineDao dao;
    private Medicine med;
    private int id = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityDetailBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());
        setSupportActionBar(b.toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        dao = AppDatabase.get(this).medicineDao();
        id = getIntent().getIntExtra("id", -1);

        b.btnTaken.setOnClickListener(v -> {
            if (med == null) return;
            AppDatabase.EXECUTOR.execute(() -> {
                long now = System.currentTimeMillis();
                dao.update(med.withLastTaken(now));
                AppDatabase.get(this).logDao().insert(
                        new IntakeLog(0, med.userId, med.id, med.name, now));
                load();
            });
        });

        b.btnEdit.setOnClickListener(v ->
                startActivity(new Intent(this, AddEditActivity.class).putExtra("id", id)));

        b.btnDelete.setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle("Delete medicine?")
                        .setMessage("This will also cancel its daily reminder.")
                        .setPositiveButton("Delete", (d, w) -> {
                            if (med == null) return;
                            AppDatabase.EXECUTOR.execute(() -> {
                                dao.delete(med);
                                ReminderScheduler.cancel(this, med.id);
                                runOnUiThread(this::finish);
                            });
                        })
                        .setNegativeButton("Cancel", null)
                        .show());
    }

    @Override
    protected void onResume() {
        super.onResume();
        AppDatabase.EXECUTOR.execute(this::load);
    }

    // Runs on the background thread, then updates the UI on the main thread.
    private void load() {
        Medicine m = dao.getById(id);
        runOnUiThread(() -> {
            if (m == null) { finish(); return; }
            med = m;
            b.tvName.setText(m.name);
            b.tvDose.setText("Dosage: " + m.dosage);
            b.tvTime.setText("Daily at " + m.timeText());
            b.tvNotes.setText(m.notes.isEmpty() ? "No notes" : m.notes);
            b.tvStatus.setText(DateUtils.isToday(m.lastTaken)
                    ? "✔ Taken today" : "Not taken yet today");
        });
    }

    @Override
    public boolean onSupportNavigateUp() { finish(); return true; }
}
