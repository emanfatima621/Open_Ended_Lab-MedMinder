package com.eman.medminder;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

@Dao
public interface UserDao {
    @Insert
    long insert(User u);

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    User getByEmail(String email);     // call from a background thread
}
