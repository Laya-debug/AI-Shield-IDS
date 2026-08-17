package com.aishield.ids.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.aishield.ids.R;
import com.aishield.ids.adapters.AlertAdapter;
import com.aishield.ids.data.local.entities.AlertEntity;
import com.aishield.ids.repository.LocalDetectionRepository;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AlertCenterFragment extends Fragment {

    private TextView tvUnreadAlertCount;
    private SwipeRefreshLayout swipeRefresh;
    private RecyclerView rvAlerts;
    private AlertAdapter adapter;
    private LocalDetectionRepository repository;
    private List<AlertEntity> fullList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_alert_center, container, false);

        repository = LocalDetectionRepository.getInstance(requireContext());

        tvUnreadAlertCount = view.findViewById(R.id.tvUnreadAlertCount);
        swipeRefresh = view.findViewById(R.id.swipeRefreshAlerts);
        rvAlerts = view.findViewById(R.id.rvAlerts);
        MaterialButton btnMarkAllRead = view.findViewById(R.id.btnMarkAllRead);
        MaterialButton btnClearAllAlerts = view.findViewById(R.id.btnClearAllAlerts);

        rvAlerts.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new AlertAdapter(new AlertAdapter.OnAlertActionListener() {
            @Override
            public void onMarkRead(AlertEntity alert, int position) {
                repository.markAlertRead(alert.getId());
                Toast.makeText(getContext(), "Alert marked as read", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onDeleteAlert(AlertEntity alert, int position) {
                repository.deleteAlert(alert.getId());
                adapter.removeItem(position);
                Toast.makeText(getContext(), "Alert deleted", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onAlertClick(AlertEntity alert) {
                showAlertDetailDialog(alert);
            }
        });
        rvAlerts.setAdapter(adapter);

        swipeRefresh.setOnRefreshListener(this::observeAlertsData);

        if (btnMarkAllRead != null) {
            btnMarkAllRead.setOnClickListener(v -> {
                repository.markAllAlertsRead();
                Toast.makeText(getContext(), "All alerts marked as read", Toast.LENGTH_SHORT).show();
            });
        }

        if (btnClearAllAlerts != null) {
            btnClearAllAlerts.setOnClickListener(v -> {
                repository.clearAllData();
                Toast.makeText(getContext(), "All security alerts cleared", Toast.LENGTH_SHORT).show();
            });
        }

        observeAlertsData();
        return view;
    }

    private void observeAlertsData() {
        repository.getAllAlertsLiveData().observe(getViewLifecycleOwner(), list -> {
            swipeRefresh.setRefreshing(false);
            if (list != null) {
                fullList = list;
                adapter.setItems(fullList);
                updateUnreadCount();
            }
        });
    }

    private void updateUnreadCount() {
        long unread = fullList.stream().filter(alert -> !alert.isRead()).count();
        if (tvUnreadAlertCount != null) {
            if (unread > 0) {
                tvUnreadAlertCount.setText(unread + " New Intrusion Alerts Pending");
                tvUnreadAlertCount.setTextColor(requireContext().getColor(R.color.threat_critical));
            } else {
                tvUnreadAlertCount.setText("All Intrusion Alerts Reviewed");
                tvUnreadAlertCount.setTextColor(requireContext().getColor(R.color.status_safe));
            }
        }
    }

    private void showAlertDetailDialog(AlertEntity alert) {
        if (getContext() == null) return;
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_threat_detail, null);

        TextView dialogSeverity = dialogView.findViewById(R.id.dialogSeverity);
        TextView dialogAttackType = dialogView.findViewById(R.id.dialogAttackType);
        TextView dialogDetails = dialogView.findViewById(R.id.dialogDetails);
        MaterialButton btnCloseDialog = dialogView.findViewById(R.id.btnCloseDialog);

        dialogSeverity.setText(alert.getSeverity().toUpperCase());
        dialogAttackType.setText(alert.getTitle());

        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy HH:mm:ss", Locale.getDefault());
        String info = "Source IP: " + alert.getSrcIp() +
                "\nSeverity Level: " + alert.getSeverity() +
                "\nMessage: " + alert.getMessage() +
                "\nDetection Time: " + sdf.format(new Date(alert.getTimestamp())) +
                "\nAlert Status: " + (alert.isRead() ? "Read" : "Unread (Pending Review)");
        dialogDetails.setText(info);

        androidx.appcompat.app.AlertDialog dialog = new MaterialAlertDialogBuilder(getContext())
                .setView(dialogView)
                .create();

        btnCloseDialog.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }
}
