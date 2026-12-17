package com.eman.medminder;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.text.format.DateUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.eman.medminder.databinding.FragmentHomeBinding;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {
    private FragmentHomeBinding b;
    private MedViewModel vm;
    private MedicineAdapter adapter;
    private List<Medicine> all = new ArrayList<>();

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        b = FragmentHomeBinding.inflate(inflater, container, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        vm = new ViewModelProvider(requireActivity()).get(MedViewModel.class);
        b.tvGreeting.setText("Hello, " + new SessionManager(requireContext()).getName());

        adapter = new MedicineAdapter(
                m -> startActivity(new Intent(requireContext(), DetailActivity.class)
                        .putExtra("id", m.id)),
                (m, taken) -> vm.setTaken(m, taken));
        b.recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        b.recycler.setAdapter(adapter);

        // Swipe left/right to delete, with Undo
        new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0,
                ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override public boolean onMove(@NonNull RecyclerView r, @NonNull RecyclerView.ViewHolder v,
                                            @NonNull RecyclerView.ViewHolder t) { return false; }
            @Override public void onSwiped(@NonNull RecyclerView.ViewHolder vh, int dir) {
                Medicine m = adapter.medicineAt(vh.getBindingAdapterPosition());
                vm.delete(m);
                Snackbar.make(b.getRoot(), m.name + " deleted", Snackbar.LENGTH_LONG)
                        .setAction("UNDO", v -> vm.restore(m)).show();
            }
        }).attachToRecyclerView(b.recycler);

        vm.getMedicines().observe(getViewLifecycleOwner(), list -> {
            all = list;
            applyFilter();
            updateProgress();
        });

        b.etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int c, int d) { }
            @Override public void onTextChanged(CharSequence s, int a, int c, int d) { }
            @Override public void afterTextChanged(Editable s) { applyFilter(); }
        });

        b.fab.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), AddEditActivity.class)));
    }

    private void applyFilter() {
        if (b == null) return;
        String q = String.valueOf(b.etSearch.getText()).trim().toLowerCase();
        List<Medicine> list = new ArrayList<>();
        for (Medicine m : all) {
            if (q.isEmpty() || m.name.toLowerCase().contains(q)) list.add(m);
        }
        adapter.submitList(list);
        b.emptyView.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void updateProgress() {
        if (b == null) return;
        int taken = 0;
        for (Medicine m : all) if (DateUtils.isToday(m.lastTaken)) taken++;
        b.tvProgress.setText("Today: " + taken + " of " + all.size() + " taken");
        b.progress.setMax(Math.max(all.size(), 1));
        b.progress.setProgress(taken);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        b = null;
    }
}
