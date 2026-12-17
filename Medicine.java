package com.eman.medminder;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.util.Objects;

@Entity(tableName = "medicines")
public class Medicine {
    @PrimaryKey(autoGenerate = true)
    public final int id;
    public final int userId;          // owner of this medicine
    @NonNull public final String name;
    @NonNull public final String dosage;
    public final int hour;
    public final int minute;
    @NonNull public final String notes;
    public final long lastTaken;      // timestamp of last "taken" tap, 0 = never

    public Medicine(int id, int userId, @NonNull String name, @NonNull String dosage,
                    int hour, int minute, @NonNull String notes, long lastTaken) {
        this.id = id;
        this.userId = userId;
        this.name = name;
        this.dosage = dosage;
        this.hour = hour;
        this.minute = minute;
        this.notes = notes;
        this.lastTaken = lastTaken;
    }

    public String timeText() {
        return String.format("%02d:%02d", hour, minute);
    }

    public Medicine withId(int newId) {
        return new Medicine(newId, userId, name, dosage, hour, minute, notes, lastTaken);
    }

    public Medicine withLastTaken(long t) {
        return new Medicine(id, userId, name, dosage, hour, minute, notes, t);
    }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Medicine)) return false;
        Medicine m = (Medicine) o;
        return id == m.id && userId == m.userId && hour == m.hour && minute == m.minute
                && lastTaken == m.lastTaken && name.equals(m.name)
                && dosage.equals(m.dosage) && notes.equals(m.notes);
    }

    @Override public int hashCode() {
        return Objects.hash(id, userId, name, dosage, hour, minute, notes, lastTaken);
    }
}
