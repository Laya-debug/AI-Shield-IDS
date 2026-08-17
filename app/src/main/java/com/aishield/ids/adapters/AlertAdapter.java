package com.aishield.ids.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.aishield.ids.R;
import com.aishield.ids.data.local.entities.AlertEntity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AlertAdapter extends RecyclerView.Adapter<AlertAdapter.AlertViewHolder> {

    public interface OnAlertActionListener {
        void onMarkRead(AlertEntity alert, int position);
        void onDeleteAlert(AlertEntity alert, int position);
        void onAlertClick(AlertEntity alert);
    }

    private final List<AlertEntity> items = new ArrayList<>();
    private final OnAlertActionListener listener;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());

    public AlertAdapter(OnAlertActionListener listener) {
        this.listener = listener;
    }

    public void setItems(List<AlertEntity> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    public void removeItem(int position) {
        if (position >= 0 && position < items.size()) {
            items.remove(position);
            notifyItemRemoved(position);
        }
    }

    @NonNull
    @Override
    public AlertViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_alert, parent, false);
        return new AlertViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AlertViewHolder holder, int position) {
        AlertEntity alert = items.get(position);

        holder.tvAlertAttackType.setText(alert.getTitle());
        String severity = alert.getSeverity() != null ? alert.getSeverity().toUpperCase() : "LOW";
        holder.tvAlertSeverity.setText(severity);
        holder.tvAlertSourceIp.setText(alert.getMessage());
        holder.tvAlertTimestamp.setText(dateFormat.format(new Date(alert.getTimestamp())));

        // Unread indicator dot
        if (holder.unreadDot != null) {
            holder.unreadDot.setVisibility(alert.isRead() ? View.GONE : View.VISIBLE);
        }
        if (holder.btnMarkRead != null) {
            holder.btnMarkRead.setVisibility(alert.isRead() ? View.GONE : View.VISIBLE);
        }

        switch (severity) {
            case "CRITICAL":
                holder.tvAlertSeverity.setBackgroundResource(R.drawable.bg_badge_red);
                holder.tvAlertSeverity.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.threat_critical));
                break;
            case "HIGH":
                holder.tvAlertSeverity.setBackgroundResource(R.drawable.bg_badge_orange);
                holder.tvAlertSeverity.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.threat_high));
                break;
            case "MEDIUM":
                holder.tvAlertSeverity.setBackgroundResource(R.drawable.bg_badge_yellow);
                holder.tvAlertSeverity.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.threat_medium));
                break;
            default:
                holder.tvAlertSeverity.setBackgroundResource(R.drawable.bg_badge_green);
                holder.tvAlertSeverity.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.threat_low));
                break;
        }

        if (holder.btnMarkRead != null) {
            holder.btnMarkRead.setOnClickListener(v -> {
                alert.setRead(true);
                notifyItemChanged(holder.getAdapterPosition());
                if (listener != null) listener.onMarkRead(alert, holder.getAdapterPosition());
            });
        }

        if (holder.btnDeleteAlert != null) {
            holder.btnDeleteAlert.setOnClickListener(v -> {
                if (listener != null) listener.onDeleteAlert(alert, holder.getAdapterPosition());
            });
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onAlertClick(alert);
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class AlertViewHolder extends RecyclerView.ViewHolder {
        TextView tvAlertAttackType, tvAlertSeverity, tvAlertSourceIp, tvAlertTimestamp, btnMarkRead;
        View unreadDot;
        ImageButton btnDeleteAlert;

        public AlertViewHolder(@NonNull View itemView) {
            super(itemView);
            tvAlertAttackType = itemView.findViewById(R.id.tvAlertAttackType);
            tvAlertSeverity = itemView.findViewById(R.id.tvAlertSeverity);
            tvAlertSourceIp = itemView.findViewById(R.id.tvAlertSourceIp);
            tvAlertTimestamp = itemView.findViewById(R.id.tvAlertTimestamp);
            btnMarkRead = itemView.findViewById(R.id.btnMarkRead);
            unreadDot = itemView.findViewById(R.id.unreadDot);
            btnDeleteAlert = itemView.findViewById(R.id.btnDeleteAlert);
        }
    }
}
