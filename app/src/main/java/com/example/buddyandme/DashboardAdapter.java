package com.example.buddyandme;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class DashboardAdapter extends RecyclerView.Adapter<DashboardAdapter.ModuleViewHolder> {

    public interface OnModuleClickListener {
        void onModuleClick(DashboardModule module, View anchorView);
        void onModuleLongClick(DashboardModule module, int position, View itemView);
        void onModulePopupAction(DashboardModule module, int itemId);
    }

    private final List<DashboardModule> modules;
    private final OnModuleClickListener listener;

    public DashboardAdapter(List<DashboardModule> modules, OnModuleClickListener listener) {
        this.modules = modules;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ModuleViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_dashboard_module, parent, false);
        return new ModuleViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ModuleViewHolder holder, int position) {
        DashboardModule module = modules.get(position);
        holder.txtTitle.setText(module.getTitle());
        holder.imgIcon.setImageResource(module.getIconResId());

        holder.cardRoot.setOnClickListener(v -> listener.onModuleClick(module, v));

        holder.cardRoot.setOnLongClickListener(v -> {
            listener.onModuleLongClick(module, holder.getAdapterPosition(), v);
            return true;
        });

        holder.imgMore.setOnClickListener(anchor -> {
            PopupMenu popupMenu = new PopupMenu(anchor.getContext(), anchor);
            popupMenu.getMenuInflater().inflate(R.menu.menu_item_popup, popupMenu.getMenu());
            popupMenu.setOnMenuItemClickListener(item -> {
                listener.onModulePopupAction(module, item.getItemId());
                return true;
            });
            popupMenu.show();
        });
    }

    @Override
    public int getItemCount() {
        return modules.size();
    }

    static class ModuleViewHolder extends RecyclerView.ViewHolder {
        View cardRoot;
        ImageView imgIcon;
        TextView txtTitle;
        ImageButton imgMore;

        ModuleViewHolder(@NonNull View itemView) {
            super(itemView);
            cardRoot = itemView.findViewById(R.id.cardRoot);
            imgIcon = itemView.findViewById(R.id.imgIcon);
            txtTitle = itemView.findViewById(R.id.txtTitle);
            imgMore = itemView.findViewById(R.id.imgMore);
        }
    }
}