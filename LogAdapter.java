package com.eman.medminder;

import android.text.format.DateUtils;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.eman.medminder.databinding.ItemLogBinding;

public class LogAdapter extends ListAdapter<IntakeLog, LogAdapter.VH> {

    private static final DiffUtil.ItemCallback<IntakeLog> DIFF = new DiffUtil.ItemCallback<IntakeLog>() {
        @Override public boolean areItemsTheSame(@NonNull IntakeLog a, @NonNull IntakeLog b) {
            return a.id == b.id;
        }
        @Override public boolean areContentsTheSame(@NonNull IntakeLog a, @NonNull IntakeLog b) {
            return a.equals(b);
        }
    };

    public LogAdapter() { super(DIFF); }

    static class VH extends RecyclerView.ViewHolder {
        final ItemLogBinding b;
        VH(ItemLogBinding b) { super(b.getRoot()); this.b = b; }
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(ItemLogBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        IntakeLog l = getItem(position);
        h.b.tvLogName.setText(l.medicineName);
        h.b.tvLogTime.setText(DateUtils.formatDateTime(h.b.getRoot().getContext(), l.takenAt,
                DateUtils.FORMAT_SHOW_DATE | DateUtils.FORMAT_SHOW_TIME | DateUtils.FORMAT_ABBREV_MONTH));
    }
}
