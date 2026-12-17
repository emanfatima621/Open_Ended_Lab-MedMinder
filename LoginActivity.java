package com.eman.medminder;

import android.content.Intent;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.credentials.Credential;
import androidx.credentials.CredentialManager;
import androidx.credentials.CredentialManagerCallback;
import androidx.credentials.CustomCredential;
import androidx.credentials.GetCredentialRequest;
import androidx.credentials.GetCredentialResponse;
import androidx.credentials.exceptions.GetCredentialException;

import com.eman.medminder.databinding.ActivityLoginBinding;
import com.google.android.libraries.identity.googleid.GetGoogleIdOption;
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential;

public class LoginActivity extends AppCompatActivity {
    private ActivityLoginBinding b;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        session = new SessionManager(this);
        if (session.isLoggedIn()) { openMain(); return; }   // already signed in

        b = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());

        b.btnLogin.setOnClickListener(v -> login());
        b.btnGoogle.setOnClickListener(v -> googleSignIn());
        b.btnRegister.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }

    // ---------- email + password ----------
    private void login() {
        String email = String.valueOf(b.etEmail.getText()).trim().toLowerCase();
        String pass = String.valueOf(b.etPassword.getText());
        b.tilEmail.setError(email.isEmpty() ? "Email required" : null);
        b.tilPassword.setError(pass.isEmpty() ? "Password required" : null);
        if (email.isEmpty() || pass.isEmpty()) return;

        AppDatabase.EXECUTOR.execute(() -> {
            User u = AppDatabase.get(this).userDao().getByEmail(email);
            boolean googleOnly = u != null && u.passwordHash.isEmpty();
            boolean ok = u != null && !googleOnly && u.passwordHash.equals(AuthUtil.hash(u.salt, pass));
            runOnUiThread(() -> {
                if (ok) {
                    session.signIn(u.id, u.name, u.email);
                    openMain();
                } else if (googleOnly) {
                    b.tilPassword.setError("This account uses Google sign-in");
                } else {
                    b.tilPassword.setError("Invalid email or password");
                }
            });
        });
    }

    // ---------- Sign in with Google ----------
    private void googleSignIn() {
        String clientId = getString(R.string.google_web_client_id);
        if (clientId.startsWith("YOUR_")) {
            Toast.makeText(this, "Add your Web Client ID in strings.xml first (see README)",
                    Toast.LENGTH_LONG).show();
            return;
        }
        GetGoogleIdOption option = new GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(clientId)
                .build();
        GetCredentialRequest request = new GetCredentialRequest.Builder()
                .addCredentialOption(option).build();

        CredentialManager.create(this).getCredentialAsync(this, request,
                new CancellationSignal(), ContextCompat.getMainExecutor(this),
                new CredentialManagerCallback<GetCredentialResponse, GetCredentialException>() {
                    @Override
                    public void onResult(GetCredentialResponse result) {
                        Credential c = result.getCredential();
                        if (c instanceof CustomCredential && GoogleIdTokenCredential
                                .TYPE_GOOGLE_ID_TOKEN_CREDENTIAL.equals(c.getType())) {
                            GoogleIdTokenCredential g = GoogleIdTokenCredential
                                    .createFrom(((CustomCredential) c).getData());
                            saveGoogleUser(g.getId(), g.getDisplayName());
                        }
                    }

                    @Override
                    public void onError(@NonNull GetCredentialException e) {
                        Toast.makeText(LoginActivity.this,
                                "Google sign-in failed: " + e.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void saveGoogleUser(String email, String displayName) {
        String mail = email.toLowerCase();
        String name = (displayName == null || displayName.isEmpty()) ? mail : displayName;
        AppDatabase.EXECUTOR.execute(() -> {
            UserDao dao = AppDatabase.get(this).userDao();
            User u = dao.getByEmail(mail);
            int id = (u != null) ? u.id : (int) dao.insert(new User(0, name, mail, "", ""));
            String finalName = (u != null) ? u.name : name;
            runOnUiThread(() -> {
                session.signIn(id, finalName, mail);
                openMain();
            });
        });
    }

    private void openMain() {
        Intent i = new Intent(this, MainActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }
}
