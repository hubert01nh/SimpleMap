package com.simpleMap.hubertN.savedLogic;

import android.annotation.SuppressLint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;

import com.simpleMap.hubertN.R;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class SavedLocationAdapter extends ListAdapter<SavedLocationEntity, SavedLocationAdapter.SavedViewHolder> {
    private final Set<Long> selectedIds = new HashSet<>();
    private final OnLocationClickListener listener;
    private static final DiffUtil.ItemCallback<SavedLocationEntity> DIFF_CALLBACK = new DiffUtil.ItemCallback<>() {
        @Override
        public boolean areItemsTheSame(@NonNull SavedLocationEntity oldItem, @NonNull SavedLocationEntity newItem) {
            return oldItem.id == newItem.id;
        }
        @Override
        public boolean areContentsTheSame(@NonNull SavedLocationEntity oldItem, @NonNull SavedLocationEntity newItem) {
            return Objects.equals(oldItem.longitude, newItem.longitude) && Objects.equals(oldItem.latitude, newItem.latitude)
                    && Objects.equals(oldItem.title, newItem.title) && Objects.equals(oldItem.description, newItem.description);
        }
    };

    public interface OnLocationClickListener {
        void onLocationClicked(SavedLocationEntity location);
    }

    public SavedLocationAdapter(OnLocationClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    @NonNull
    @Override
    public SavedViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.savedlocation_listitem, parent, false);
        return new SavedViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SavedViewHolder holder, int position) {
        SavedLocationEntity location = getItem(position);
        holder.bind(location);
        holder.itemView.setOnClickListener(v -> listener.onLocationClicked(location));
        holder.checkBox.setOnCheckedChangeListener(null);
        holder.checkBox.setChecked(selectedIds.contains(location.id));
        holder.checkBox.setOnCheckedChangeListener((buttonView, checked) -> {
            if (checked) {
                selectedIds.add(location.id);
            } else {
                selectedIds.remove(location.id);
            }
        });
    }

    public List<SavedLocationEntity> getSelectedLocations() {
        List<SavedLocationEntity> selected = new ArrayList<>();
        for (SavedLocationEntity location : getCurrentList()) {
            if (selectedIds.contains(location.id)) {
                selected.add(location);
            }
        }
        return selected;
    }

    @SuppressLint("NotifyDataSetChanged")
    public void clearSelection() {
        selectedIds.clear();
        notifyDataSetChanged();
    }

    @SuppressLint("NotifyDataSetChanged")
    public void removeSelectionsNotInList() {
        Set<Long> existingIds = new HashSet<>();
        for (SavedLocationEntity location : getCurrentList()) {
            existingIds.add(location.id);
        }
        selectedIds.retainAll(existingIds);
        notifyDataSetChanged();
    }

    static class SavedViewHolder extends androidx.recyclerview.widget.RecyclerView.ViewHolder {
        private final TextView title;
        private final TextView coordinates;
        private final TextView description;
        private final CheckBox checkBox;

        SavedViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.savedTitle);
            coordinates = itemView.findViewById(R.id.savedCoordinates);
            description = itemView.findViewById(R.id.savedDescription);
            checkBox = itemView.findViewById(R.id.savedCheckBox);
        }

        @SuppressLint("SetTextI18n")
        void bind(SavedLocationEntity location) {
            title.setText(location.title);
            coordinates.setText(location.latitude + ", " + location.longitude);

            if (location.description == null || location.description.trim().isEmpty()) {
                description.setText("Brak opisu");
            } else {
                description.setText(location.description);
            }
        }
    }
}