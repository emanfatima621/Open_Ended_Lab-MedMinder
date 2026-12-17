package com.eman.medminder;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;

import com.eman.medminder.databinding.FragmentProfileBinding;

public class ProfileFragment extends Fragment {
    private FragmentProfileBinding b;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        b = FragmentProfileBinding.inflate(inflater, container, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        SessionManager session = new SessionManager(requireContext());
        String name = session.getName();
        b.tvName.setText(name);
        b.tvEmail.setText(session.getEmail());
        b.tvAvatar.setText(name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase());
        b.tvVersion.setText("MedMinder v1.0");

        SharedPreferences prefs = requireContext()
                .getSharedPreferences("settings", Context.MODE_PRIVATE);
        b.switchDark.setChecked(prefs.getBoolean("dark", false));
        b.switchDark.setOnCheckedChangeListener((v, dark) -> {
            prefs.edit().putBoolean("dark", dark).apply();
            AppCompatDelegate.setDefaultNightMode(
                    dark ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
        });

        b.btnLogout.setOnClickListener(v -> new AlertDialog.Builder(requireContext())
                .setTitle("Sign out?")
                .setMessage("You will need to sign in again to see your medicines.")
                .setPositiveButton("Sign out", (d, w) -> {
                    session.signOut();
                    Intent i = new Intent(requireContext(), LoginActivity.class);
                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(i);
                })
                .setNegativeButton("Cancel", null)
                .show());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        b = null;
    }
}
