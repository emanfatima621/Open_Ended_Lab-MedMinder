package com.eman.medminder;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import java.util.List;

public class MedViewModel extends AndroidViewModel {
    private final MedicineDao dao;
    private final LogDao logDao;
    private final int userId;
    private final LiveData<List<Medicine>> medicines;
    private final LiveData<List<IntakeLog>> logs;

    public MedViewModel(@NonNull Application app) {
        super(app);
        AppDatabase db = AppDatabase.get(app);
        dao = db.medicineDao();
        logDao = db.logDao();
        userId = new SessionManager(app).getUserId();
        medicines = dao.getAll(userId);
        logs = logDao.getAll(userId);
    }

    public LiveData<List<Medicine>> getMedicines() { return medicines; }
    public LiveData<List<IntakeLog>> getLogs() { return logs; }

    public void delete(Medicine m) {
        AppDatabase.EXECUTOR.execute(() -> {
            dao.delete(m);
            ReminderScheduler.cancel(getApplication(), m.id);
        });
    }

    public void restore(Medicine m) {
        AppDatabase.EXECUTOR.execute(() -> {
            int newId = (int) dao.insert(m);
            ReminderScheduler.schedule(getApplication(), m.withId(newId));
        });
    }

    public void setTaken(Medicine m, boolean taken) {
        AppDatabase.EXECUTOR.execute(() -> {
            long now = System.currentTimeMillis();
            dao.update(m.withLastTaken(taken ? now : 0L));
            if (taken) {
                logDao.insert(new IntakeLog(0, m.userId, m.id, m.name, now));
            } else {
                logDao.deleteSince(m.id, IntakeLog.startOfToday());
            }
        });
    }

    public void clearHistory() {
        AppDatabase.EXECUTOR.execute(() -> logDao.clearAll(userId));
    }
}
