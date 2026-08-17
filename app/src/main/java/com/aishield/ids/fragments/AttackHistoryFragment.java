package com.aishield.ids.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.aishield.ids.R;
import com.aishield.ids.adapters.AttackHistoryAdapter;
import com.aishield.ids.data.local.entities.ThreatEntity;
import com.aishield.ids.repository.LocalDetectionRepository;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class AttackHistoryFragment extends Fragment {

    private TextInputEditText etSearchHistory;
    private SwipeRefreshLayout swipeRefresh;
    private RecyclerView rvAttackHistory;
    private AttackHistoryAdapter adapter;
    private LocalDetectionRepository repository;
    private List<ThreatEntity> fullList = new ArrayList<>();
    private ChipGroup chipGroupSeverity;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_attack_history, container, false);

        repository = LocalDetectionRepository.getInstance(requireContext());

        etSearchHistory = view.findViewById(R.id.etSearchHistory);
        swipeRefresh = view.findViewById(R.id.swipeRefreshHistory);
        rvAttackHistory = view.findViewById(R.id.rvAttackHistory);
        ImageButton btnExportReport = view.findViewById(R.id.btnExportReport);
        chipGroupSeverity = view.findViewById(R.id.chipGroupSeverity);

        rvAttackHistory.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new AttackHistoryAdapter(new AttackHistoryAdapter.OnAttackItemClickListener() {
            @Override
            public void onDeleteClick(ThreatEntity record, int position) {
                repository.deleteThreat(record.getId());
                adapter.removeItem(position);
                Toast.makeText(getContext(), "Threat record deleted", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onItemClick(ThreatEntity record) {
                showThreatDetailDialog(record);
            }
        });
        rvAttackHistory.setAdapter(adapter);

        swipeRefresh.setOnRefreshListener(this::observeHistoryData);
        if (btnExportReport != null) {
            btnExportReport.setOnClickListener(v -> showExportDialog());
        }

        if (etSearchHistory != null) {
            etSearchHistory.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    applyFilters();
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });
        }

        if (chipGroupSeverity != null) {
            chipGroupSeverity.setOnCheckedStateChangeListener((group, checkedIds) -> applyFilters());
        }

        observeHistoryData();
        return view;
    }

    private void observeHistoryData() {
        repository.getAllThreatsLiveData().observe(getViewLifecycleOwner(), list -> {
            swipeRefresh.setRefreshing(false);
            if (list != null) {
                fullList = list;
                applyFilters();
            }
        });
    }

    private void applyFilters() {
        String query = (etSearchHistory != null && etSearchHistory.getText() != null)
                ? etSearchHistory.getText().toString().trim().toLowerCase() : "";

        int checkedChipId = chipGroupSeverity != null ? chipGroupSeverity.getCheckedChipId() : View.NO_ID;

        List<ThreatEntity> filtered = fullList.stream().filter(record -> {
            boolean matchesSearch = query.isEmpty() ||
                    record.getAttackType().toLowerCase().contains(query) ||
                    record.getSrcIp().toLowerCase().contains(query) ||
                    record.getDstIp().toLowerCase().contains(query) ||
                    record.getProtocol().toLowerCase().contains(query);

            boolean matchesChip = true;
            if (checkedChipId == R.id.chipSeverityCritical) {
                matchesChip = "CRITICAL".equalsIgnoreCase(record.getThreatLevel());
            } else if (checkedChipId == R.id.chipSeverityHigh) {
                matchesChip = "HIGH".equalsIgnoreCase(record.getThreatLevel());
            }

            return matchesSearch && matchesChip;
        }).collect(Collectors.toList());

        adapter.setItems(filtered);
    }

    private void showExportDialog() {
        if (getContext() == null) return;
        new MaterialAlertDialogBuilder(getContext())
                .setTitle("Export Cybersecurity Report")
                .setMessage("Select report export format for " + fullList.size() + " attack log entries:")
                .setPositiveButton("EXPORT AS CSV", (dialog, which) -> exportCsvReport())
                .setNeutralButton("SHARE SUMMARY", (dialog, which) -> exportTextSummary())
                .setNegativeButton("CANCEL", null)
                .show();
    }

    private void exportCsvReport() {
        StringBuilder csv = new StringBuilder();
        csv.append("ID,Attack Type,Threat Level,Source IP,Source Port,Destination IP,Destination Port,Protocol,Packet Size (Bytes),AI Confidence (%),Timestamp\n");
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());

        for (ThreatEntity rec : fullList) {
            csv.append(rec.getId()).append(",")
               .append("\"").append(rec.getAttackType()).append("\",")
               .append(rec.getThreatLevel()).append(",")
               .append(rec.getSrcIp()).append(",")
               .append(rec.getSrcPort()).append(",")
               .append(rec.getDstIp()).append(",")
               .append(rec.getDstPort()).append(",")
               .append(rec.getProtocol()).append(",")
               .append(rec.getPacketSize()).append(",")
               .append(String.format(Locale.US, "%.1f", rec.getConfidence())).append("%,")
               .append("\"").append(sdf.format(new Date(rec.getTimestamp()))).append("\"\n");
        }

        Intent sendIntent = new Intent(Intent.ACTION_SEND);
        sendIntent.setType("text/csv");
        sendIntent.putExtra(Intent.EXTRA_SUBJECT, "AI Shield IDS - Security Attack Log CSV Report");
        sendIntent.putExtra(Intent.EXTRA_TEXT, csv.toString());

        Intent chooser = Intent.createChooser(sendIntent, "Export Attack Log CSV");
        if (getContext() != null) {
            startActivity(chooser);
        }
        Toast.makeText(getContext(), "Exporting CSV Report (" + fullList.size() + " records)...", Toast.LENGTH_SHORT).show();
    }

    private void exportTextSummary() {
        StringBuilder summary = new StringBuilder();
        summary.append("=== AI SHIELD IDS ON-DEVICE SECURITY REPORT ===\n");
        summary.append("Generated: ").append(new Date()).append("\n");
        summary.append("Total Recorded Intrusions: ").append(fullList.size()).append("\n\n");

        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault());
        for (int i = 0; i < Math.min(10, fullList.size()); i++) {
            ThreatEntity rec = fullList.get(i);
            summary.append(i + 1).append(". [").append(rec.getThreatLevel()).append("] ")
                   .append(rec.getAttackType()).append(" | Src: ").append(rec.getSrcIp())
                   .append(" -> Dst: ").append(rec.getDstIp())
                   .append(" (").append(sdf.format(new Date(rec.getTimestamp()))).append(")\n");
        }

        Intent sendIntent = new Intent(Intent.ACTION_SEND);
        sendIntent.setType("text/plain");
        sendIntent.putExtra(Intent.EXTRA_SUBJECT, "AI Shield IDS Security Summary");
        sendIntent.putExtra(Intent.EXTRA_TEXT, summary.toString());

        Intent chooser = Intent.createChooser(sendIntent, "Share Security Summary");
        if (getContext() != null) {
            startActivity(chooser);
        }
    }

    private void showThreatDetailDialog(ThreatEntity record) {
        if (getContext() == null) return;
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_threat_detail, null);

        TextView dialogSeverity = dialogView.findViewById(R.id.dialogSeverity);
        TextView dialogAttackType = dialogView.findViewById(R.id.dialogAttackType);
        TextView dialogDetails = dialogView.findViewById(R.id.dialogDetails);
        MaterialButton btnCloseDialog = dialogView.findViewById(R.id.btnCloseDialog);

        dialogSeverity.setText(record.getThreatLevel().toUpperCase());
        dialogAttackType.setText(record.getAttackType());

        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy HH:mm:ss", Locale.getDefault());
        String info = "Source IP: " + record.getSrcIp() + ":" + record.getSrcPort() +
                "\nDestination IP: " + record.getDstIp() + ":" + record.getDstPort() +
                "\nProtocol: " + record.getProtocol() +
                "\nPacket Size: " + (record.getPacketSize() / 1024) + " KB" +
                "\nAI Confidence: " + String.format(Locale.US, "%.1f", record.getConfidence()) + "%" +
                "\nDetection Time: " + sdf.format(new Date(record.getTimestamp()));
        dialogDetails.setText(info);

        androidx.appcompat.app.AlertDialog dialog = new MaterialAlertDialogBuilder(getContext())
                .setView(dialogView)
                .create();

        btnCloseDialog.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }
}
