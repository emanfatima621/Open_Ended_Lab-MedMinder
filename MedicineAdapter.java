package com.eman.medminder;

import android.text.format.DateUtils;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.eman.medminder.databinding.ItemMedicineBinding;

public class MedicineAdapter extends ListAdapter<Medicine, MedicineAdapter.VH> {

    public interface OnItemClick { void onClick(Medicine m); }
    public interface OnTakenChange { void onChange(Medicine m, boolean taken); }

    private final OnItemClick onClick;
    private final OnTakenChange onTaken;

    private static final DiffUtil.ItemCallback<Medicine> DIFF = new DiffUtil.ItemCallback<Medicine>() {
        @Override public boolean areItemsTheSame(@NonNull Medicine a, @NonNull Medicine b) {
            return a.id == b.id;
        }
        @Override public boolean areContentsTheSame(@NonNull Medicine a, @NonNull Medicine b) {
            return a.equals(b);
        }
    };

    public MedicineAdapter(OnItemClick onClick, OnTakenChange onTaken) {
        super(DIFF);
        this.onClick = onClick;
        this.onTaken = onTaken;
    }

    static class VH extends RecyclerView.ViewHolder {
        final ItemMedicineBinding b;
        VH(ItemMedicineBinding b) { super(b.getRoot()); this.b = b; }
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(ItemMedicineBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Medicine m = getItem(position);
        h.b.tvName.setText(m.name);
        h.b.tvDose.setText(m.dosage);
        h.b.tvTime.setText(m.timeText());
        h.b.cbTaken.setOnCheckedChangeListener(null);
        h.b.cbTaken.setChecked(DateUtils.isToday(m.lastTaken));
        h.b.cbTaken.setOnCheckedChangeListener((v, checked) -> onTaken.onChange(m, checked));
        h.b.getRoot().setOnClickListener(v -> onClick.onClick(m));
    }

    public Medicine medicineAt(int position) { return getItem(position); }
}
