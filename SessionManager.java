package com.eman.medminder;

import android.content.Context;
import android.content.SharedPreferences;

// Remembers who is signed in (SharedPreferences).
public class SessionManager {
    private final SharedPreferences prefs;

    public SessionManager(Context ctx) {
        prefs = ctx.getApplicationContext().getSharedPreferences("session", Context.MODE_PRIVATE);
    }

    public void signIn(int userId, String name, String email) {
        prefs.edit().putInt("userId", userId).putString("name", name)
                .putString("email", email).apply();
    }

    public int getUserId() { return prefs.getInt("userId", -1); }
    public String getName() { return prefs.getString("name", ""); }
    public String getEmail() { return prefs.getString("email", ""); }
    public boolean isLoggedIn() { return getUserId() != -1; }
    public void signOut() { prefs.edit().clear().apply(); }
}
