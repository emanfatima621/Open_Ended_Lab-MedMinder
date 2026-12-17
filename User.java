package com.eman.medminder;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "users", indices = {@Index(value = "email", unique = true)})
public class User {
    @PrimaryKey(autoGenerate = true)
    public final int id;
    @NonNull public final String name;
    @NonNull public final String email;
    @NonNull public final String salt;
    @NonNull public final String passwordHash;

    public User(int id, @NonNull String name, @NonNull String email,
                @NonNull String salt, @NonNull String passwordHash) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.salt = salt;
        this.passwordHash = passwordHash;
    }
}
