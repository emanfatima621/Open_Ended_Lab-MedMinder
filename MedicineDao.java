package com.eman.medminder;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface MedicineDao {
    @Query("SELECT * FROM medicines WHERE userId = :userId ORDER BY hour, minute")
    LiveData<List<Medicine>> getAll(int userId);

    @Query("SELECT * FROM medicines WHERE id = :id")
    Medicine getById(int id);          // call from a background thread

    @Query("SELECT * FROM medicines")
    List<Medicine> getAllNow();        // used to re-schedule alarms after reboot

    @Insert
    long insert(Medicine m);

    @Update
    void update(Medicine m);

    @Delete
    void delete(Medicine m);
}
