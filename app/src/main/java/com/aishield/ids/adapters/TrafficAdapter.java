package com.aishield.ids.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.aishield.ids.R;
import com.aishield.ids.data.local.entities.TrafficEntity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TrafficAdapter extends RecyclerView.Adapter<TrafficAdapter.TrafficViewHolder> {

    private final List<TrafficEntity> items = new ArrayList<>();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("HH:mm:ss", Locale.getDefault());

    public void setItems(List<TrafficEntity> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TrafficViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_traffic_record, parent, false);
        return new TrafficViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TrafficViewHolder holder, int position) {
        TrafficEntity traffic = items.get(position);
        holder.tvProtocol.setText(traffic.getProtocol());
        holder.tvTimestamp.setText(dateFormat.format(new Date(traffic.getTimestamp())));
        holder.tvSourceIp.setText(traffic.getSrcIp() + ":" + traffic.getSrcPort());
        holder.tvDestIp.setText(traffic.getDstIp() + ":" + traffic.getDstPort());

        String predictionStr = "AI: " + traffic.getAttackType() + " (" + String.format(Locale.US, "%.1f", traffic.getConfidence()) + "%)";
        holder.tvAiPrediction.setText(predictionStr);

        String status = traffic.getStatus() != null ? traffic.getStatus().toUpperCase() : "NORMAL";
        holder.tvStatusBadge.setText(status);

        if ("CRITICAL".equals(status) || "MALICIOUS".equals(status)) {
            holder.tvStatusBadge.setBackgroundResource(R.drawable.bg_badge_red);
            holder.tvStatusBadge.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.threat_critical));
        } else if ("SUSPICIOUS".equals(status) || "WARNING".equals(status)) {
            holder.tvStatusBadge.setBackgroundResource(R.drawable.bg_badge_orange);
            holder.tvStatusBadge.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.threat_high));
        } else {
            holder.tvStatusBadge.setBackgroundResource(R.drawable.bg_badge_green);
            holder.tvStatusBadge.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.status_safe));
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class TrafficViewHolder extends RecyclerView.ViewHolder {
        TextView tvProtocol, tvTimestamp, tvSourceIp, tvDestIp, tvAiPrediction, tvStatusBadge;

        public TrafficViewHolder(@NonNull View itemView) {
            super(itemView);
            tvProtocol = itemView.findViewById(R.id.tvProtocol);
            tvTimestamp = itemView.findViewById(R.id.tvTimestamp);
            tvSourceIp = itemView.findViewById(R.id.tvSourceIp);
            tvDestIp = itemView.findViewById(R.id.tvDestIp);
            tvAiPrediction = itemView.findViewById(R.id.tvAiPrediction);
            tvStatusBadge = itemView.findViewById(R.id.tvStatusBadge);
        }
    }
}
