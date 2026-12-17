package com.eman.medminder;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.util.Calendar;
import java.util.Objects;

// One row every time a dose is marked as taken (shown in the History tab).
@Entity(tableName = "intake_logs")
public class IntakeLog {
    @PrimaryKey(autoGenerate = true)
    public final int id;
    public final int userId;
    public final int medicineId;
    @NonNull public final String medicineName;
    public final long takenAt;

    public IntakeLog(int id, int userId, int medicineId, @NonNull String medicineName, long takenAt) {
        this.id = id;
        this.userId = userId;
        this.medicineId = medicineId;
        this.medicineName = medicineName;
        this.takenAt = takenAt;
    }

    public static long startOfToday() {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof IntakeLog)) return false;
        IntakeLog l = (IntakeLog) o;
        return id == l.id && userId == l.userId && medicineId == l.medicineId
                && takenAt == l.takenAt && medicineName.equals(l.medicineName);
    }

    @Override public int hashCode() {
        return Objects.hash(id, userId, medicineId, medicineName, takenAt);
    }
}
