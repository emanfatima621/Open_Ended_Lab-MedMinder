package com.eman.medminder;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface LogDao {
    @Insert
    long insert(IntakeLog log);

    @Query("SELECT * FROM intake_logs WHERE userId = :userId ORDER BY takenAt DESC")
    LiveData<List<IntakeLog>> getAll(int userId);

    @Query("DELETE FROM intake_logs WHERE medicineId = :medicineId AND takenAt >= :since")
    void deleteSince(int medicineId, long since);

    @Query("DELETE FROM intake_logs WHERE userId = :userId")
    void clearAll(int userId);
}
