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
import com.aishield.ids.data.local.entities.ThreatEntity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AttackHistoryAdapter extends RecyclerView.Adapter<AttackHistoryAdapter.AttackViewHolder> {

    public interface OnAttackItemClickListener {
        void onDeleteClick(ThreatEntity record, int position);
        void onItemClick(ThreatEntity record);
    }

    private final List<ThreatEntity> items = new ArrayList<>();
    private final OnAttackItemClickListener listener;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());

    public AttackHistoryAdapter(OnAttackItemClickListener listener) {
        this.listener = listener;
    }

    public void setItems(List<ThreatEntity> newItems) {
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
    public AttackViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_attack_history, parent, false);
        return new AttackViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AttackViewHolder holder, int position) {
        ThreatEntity record = items.get(position);

        holder.tvAttackType.setText(record.getAttackType());
        String level = record.getThreatLevel() != null ? record.getThreatLevel().toUpperCase() : "LOW";
        holder.tvThreatLevel.setText(level);
        holder.tvSourceIp.setText("Src: " + record.getSrcIp() + ":" + record.getSrcPort());
        holder.tvDestIp.setText("Dst: " + record.getDstIp() + ":" + record.getDstPort());

        String meta = "Protocol: " + record.getProtocol() + " | Confidence: " + String.format(Locale.US, "%.1f", record.getConfidence()) + "%";
        holder.tvProtocolConfidence.setText(meta);
        holder.tvTimestamp.setText(dateFormat.format(new Date(record.getTimestamp())));

        switch (level) {
            case "CRITICAL":
                holder.tvThreatLevel.setBackgroundResource(R.drawable.bg_badge_red);
                holder.tvThreatLevel.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.threat_critical));
                break;
            case "HIGH":
                holder.tvThreatLevel.setBackgroundResource(R.drawable.bg_badge_orange);
                holder.tvThreatLevel.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.threat_high));
                break;
            case "MEDIUM":
                holder.tvThreatLevel.setBackgroundResource(R.drawable.bg_badge_yellow);
                holder.tvThreatLevel.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.threat_medium));
                break;
            default:
                holder.tvThreatLevel.setBackgroundResource(R.drawable.bg_badge_green);
                holder.tvThreatLevel.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.threat_low));
                break;
        }

        if (holder.btnDelete != null) {
            holder.btnDelete.setOnClickListener(v -> {
                if (listener != null) listener.onDeleteClick(record, holder.getAdapterPosition());
            });
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onItemClick(record);
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class AttackViewHolder extends RecyclerView.ViewHolder {
        TextView tvAttackType, tvThreatLevel, tvSourceIp, tvDestIp, tvProtocolConfidence, tvTimestamp;
        ImageButton btnDelete;

        public AttackViewHolder(@NonNull View itemView) {
            super(itemView);
            tvAttackType = itemView.findViewById(R.id.tvAttackType);
            tvThreatLevel = itemView.findViewById(R.id.tvThreatLevel);
            tvSourceIp = itemView.findViewById(R.id.tvSourceIp);
            tvDestIp = itemView.findViewById(R.id.tvDestIp);
            tvProtocolConfidence = itemView.findViewById(R.id.tvProtocolConfidence);
            tvTimestamp = itemView.findViewById(R.id.tvTimestamp);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
