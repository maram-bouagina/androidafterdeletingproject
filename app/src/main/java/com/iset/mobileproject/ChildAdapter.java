package com.iset.mobileproject;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.iset.mobileproject.models.Enfant;

import java.util.ArrayList;
import java.util.List;

public class ChildAdapter extends RecyclerView.Adapter<ChildAdapter.ViewHolder> {

    public interface OnChildActionListener {
        void onClick(Enfant e);
        void onEdit(Enfant e);
        void onDelete(Enfant e);
    }

    private List<Enfant> items = new ArrayList<>();
    private OnChildActionListener listener;

    public ChildAdapter(List<Enfant> items, OnChildActionListener listener) {
        this.items = items;
        this.listener = listener;
    }

    public void setItems(List<Enfant> items) {
        this.items = items;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_enfant, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Enfant e = items.get(position);
        holder.txtName.setText(e.getNom());
        holder.txtDetails.setText(e.getAge() + " ans - " + e.getPoid() + " kg");
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onClick(e);
        });
        holder.itemView.setOnLongClickListener(v -> {
            // show popup menu for edit/delete
            android.widget.PopupMenu pm = new android.widget.PopupMenu(v.getContext(), v);
            pm.getMenu().add("Editer");
            pm.getMenu().add("Supprimer");
            pm.setOnMenuItemClickListener(item -> {
                if (item.getTitle().equals("Editer")) {
                    if (listener != null) listener.onEdit(e);
                } else if (item.getTitle().equals("Supprimer")) {
                    if (listener != null) listener.onDelete(e);
                }
                return true;
            });
            pm.show();
            return true;
        });
    }

    @Override
    public int getItemCount() { return items != null ? items.size() : 0; }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtName, txtDetails;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtName = itemView.findViewById(R.id.txtEnfantName);
            txtDetails = itemView.findViewById(R.id.txtEnfantDetails);
        }
    }
}
