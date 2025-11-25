package com.iset.mobileproject;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.iset.mobileproject.models.Vaccin;

import java.util.List;

public class VaccinAdapter extends RecyclerView.Adapter<VaccinAdapter.ViewHolder> {
    public interface OnVaccinActionListener {
        void onVaccinChecked(Vaccin v);
        void onVaccinEdit(Vaccin v);
        void onVaccinDelete(Vaccin v);
    }

    private List<Vaccin> items;
    private OnVaccinActionListener listener;

    public VaccinAdapter(List<Vaccin> items, OnVaccinActionListener listener) {
        this.items = items;
        this.listener = listener;
    }

    public void setItems(List<Vaccin> items) {
        this.items = items;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_vaccin, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Vaccin v = items.get(position);
        holder.txtNom.setText(v.getNom_v());
        holder.txtEtat.setText(v.getEtat());
        holder.txtDate.setText(v.getDate() == null ? "" : v.getDate());
        holder.chkDone.setChecked("fait".equalsIgnoreCase(v.getEtat()));
        holder.chkDone.setOnClickListener(view -> {
            if (listener != null) listener.onVaccinChecked(v);
        });
        holder.itemView.setOnLongClickListener(v1 -> {
            android.widget.PopupMenu pm = new android.widget.PopupMenu(v1.getContext(), v1);
            pm.getMenu().add("Editer");
            pm.getMenu().add("Supprimer");
            pm.setOnMenuItemClickListener(item -> {
                if (item.getTitle().equals("Editer")) {
                    if (listener != null) listener.onVaccinEdit(v);
                } else if (item.getTitle().equals("Supprimer")) {
                    if (listener != null) listener.onVaccinDelete(v);
                }
                return true;
            });
            pm.show();
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return items != null ? items.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        CheckBox chkDone;
        TextView txtNom, txtEtat;
        TextView txtDate;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            chkDone = itemView.findViewById(R.id.chkVaccinDone);
            txtNom = itemView.findViewById(R.id.txtNomVaccin);
            txtEtat = itemView.findViewById(R.id.txtEtatVaccin);
            txtDate = itemView.findViewById(R.id.txtDateVaccin);
        }
    }
}
