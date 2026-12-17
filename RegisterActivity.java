package com.eman.medminder;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;

import androidx.appcompat.app.AppCompatActivity;

import com.eman.medminder.databinding.ActivityRegisterBinding;

public class RegisterActivity extends AppCompatActivity {
    private ActivityRegisterBinding b;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());
        setSupportActionBar(b.toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        b.btnCreate.setOnClickListener(v -> register());
    }

    private void register() {
        String name = String.valueOf(b.etName.getText()).trim();
        String email = String.valueOf(b.etEmail.getText()).trim().toLowerCase();
        String pass = String.valueOf(b.etPassword.getText());
        String confirm = String.valueOf(b.etConfirm.getText());

        boolean valid = true;
        b.tilName.setError(null); b.tilEmail.setError(null);
        b.tilPassword.setError(null); b.tilConfirm.setError(null);
        if (name.isEmpty()) { b.tilName.setError("Name required"); valid = false; }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            b.tilEmail.setError("Enter a valid email"); valid = false;
        }
        if (pass.length() < 6) { b.tilPassword.setError("At least 6 characters"); valid = false; }
        if (!pass.equals(confirm)) { b.tilConfirm.setError("Passwords do not match"); valid = false; }
        if (!valid) return;

        AppDatabase.EXECUTOR.execute(() -> {
            UserDao dao = AppDatabase.get(this).userDao();
            if (dao.getByEmail(email) != null) {
                runOnUiThread(() -> b.tilEmail.setError("Email already registered"));
                return;
            }
            String salt = AuthUtil.newSalt();
            int id = (int) dao.insert(new User(0, name, email, salt, AuthUtil.hash(salt, pass)));
            runOnUiThread(() -> {
                new SessionManager(this).signIn(id, name, email);
                Intent i = new Intent(this, MainActivity.class);
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(i);
                finish();
            });
        });
    }

    @Override
    public boolean onSupportNavigateUp() { finish(); return true; }
}
