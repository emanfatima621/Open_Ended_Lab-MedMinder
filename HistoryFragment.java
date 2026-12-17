package com.eman.medminder;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.eman.medminder.databinding.FragmentHistoryBinding;

public class HistoryFragment extends Fragment {
    private FragmentHistoryBinding b;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        b = FragmentHistoryBinding.inflate(inflater, container, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        MedViewModel vm = new ViewModelProvider(requireActivity()).get(MedViewModel.class);
        LogAdapter adapter = new LogAdapter();
        b.recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        b.recycler.setAdapter(adapter);

        vm.getLogs().observe(getViewLifecycleOwner(), list -> {
            long weekAgo = System.currentTimeMillis() - 7L * 24 * 60 * 60 * 1000;
            int week = 0;
            for (IntakeLog l : list) if (l.takenAt >= weekAgo) week++;
            b.tvSummary.setText("Doses taken in the last 7 days: " + week);
            adapter.submitList(list);
            b.emptyView.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
        });

        b.btnClear.setOnClickListener(v -> new AlertDialog.Builder(requireContext())
                .setTitle("Clear history?")
                .setMessage("All your dose history will be deleted.")
                .setPositiveButton("Clear", (d, w) -> vm.clearHistory())
                .setNegativeButton("Cancel", null)
                .show());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        b = null;
    }
}
