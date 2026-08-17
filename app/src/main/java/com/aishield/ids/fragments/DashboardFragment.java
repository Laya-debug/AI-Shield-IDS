package com.aishield.ids.fragments;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.VpnService;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.aishield.ids.R;
import com.aishield.ids.activities.MainActivity;
import com.aishield.ids.adapters.AttackHistoryAdapter;
import com.aishield.ids.data.local.entities.ThreatEntity;
import com.aishield.ids.network.IDSVpnService;
import com.aishield.ids.repository.LocalDetectionRepository;
import com.aishield.ids.service.IDSForegroundService;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DashboardFragment extends Fragment {

    private TextView tvGreeting, tvSystemOperational, tvNetworkStatus, tvAiEngineStatus, tvHealthStatusText;
    private TextView tvHealthPercentage, tvTotalPackets, tvFlowsSubtext, tvTotalIntrusions, tvCriticalThreats;
    private TextView tvProtectionStatus;
    private MaterialButton btnToggleProtection, btnToggleDemoMode, btnRefreshDashboard;
    private MaterialCardView cardDemoModeBanner;
    private ProgressBar progressHealthGauge;
    private SwipeRefreshLayout swipeRefresh;
    private RecyclerView rvRecentDetections;

    private AttackHistoryAdapter adapter;
    private LocalDetectionRepository repository;

    private ActivityResultLauncher<Intent> vpnPermissionLauncher;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        vpnPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == getActivity().RESULT_OK) {
                        startProtectionService();
                    } else {
                        Toast.makeText(getContext(), "VPN Permission Denied. Network monitoring cannot start.", Toast.LENGTH_LONG).show();
                        updateProtectionUiState(false);
                    }
                }
        );
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_dashboard, container, false);

        repository = LocalDetectionRepository.getInstance(requireContext());

        tvGreeting = view.findViewById(R.id.tvGreeting);
        tvSystemOperational = view.findViewById(R.id.tvSystemOperational);
        tvProtectionStatus = view.findViewById(R.id.tvProtectionStatus);
        btnToggleProtection = view.findViewById(R.id.btnToggleProtection);
        cardDemoModeBanner = view.findViewById(R.id.cardDemoModeBanner);

        tvNetworkStatus = view.findViewById(R.id.tvNetworkStatus);
        tvAiEngineStatus = view.findViewById(R.id.tvAiEngineStatus);
        tvHealthStatusText = view.findViewById(R.id.tvHealthStatusText);
        tvHealthPercentage = view.findViewById(R.id.tvHealthPercentage);

        tvTotalPackets = view.findViewById(R.id.tvTotalPackets);
        tvFlowsSubtext = view.findViewById(R.id.tvFlowsSubtext);
        tvTotalIntrusions = view.findViewById(R.id.tvTotalIntrusions);
        tvCriticalThreats = view.findViewById(R.id.tvCriticalThreats);

        progressHealthGauge = view.findViewById(R.id.progressHealthGauge);
        swipeRefresh = view.findViewById(R.id.swipeRefreshDashboard);
        rvRecentDetections = view.findViewById(R.id.rvRecentDetections);

        btnToggleDemoMode = view.findViewById(R.id.btnToggleDemoMode);
        btnRefreshDashboard = view.findViewById(R.id.btnRefreshDashboard);
        TextView tvViewAllHistory = view.findViewById(R.id.tvViewAllHistory);

        // RecyclerView setup
        rvRecentDetections.setLayoutManager(new LinearLayoutManager(getContext()));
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
        rvRecentDetections.setAdapter(adapter);

        setupDynamicGreeting();
        setupProtectionToggle();
        setupDemoModeToggle();

        swipeRefresh.setOnRefreshListener(this::observeLiveData);
        btnRefreshDashboard.setOnClickListener(v -> {
            swipeRefresh.setRefreshing(true);
            observeLiveData();
            swipeRefresh.setRefreshing(false);
        });

        tvViewAllHistory.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).loadFragment(new AttackHistoryFragment(), "ATTACK LOG HISTORY");
            }
        });

        observeLiveData();
        return view;
    }

    private void setupDynamicGreeting() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        String timeOfDay;
        if (hour >= 5 && hour < 12) {
            timeOfDay = "Good Morning";
        } else if (hour >= 12 && hour < 17) {
            timeOfDay = "Good Afternoon";
        } else {
            timeOfDay = "Good Evening";
        }
        tvGreeting.setText(timeOfDay + ", Administrator");
    }

    private void setupProtectionToggle() {
        SharedPreferences prefs = requireContext().getSharedPreferences(IDSForegroundService.PREF_NAME, Context.MODE_PRIVATE);
        boolean isActive = prefs.getBoolean(IDSForegroundService.PREF_KEY_PROTECTION_ACTIVE, false);
        updateProtectionUiState(isActive);

        btnToggleProtection.setOnClickListener(v -> {
            boolean currentlyActive = prefs.getBoolean(IDSForegroundService.PREF_KEY_PROTECTION_ACTIVE, false);
            if (currentlyActive) {
                stopProtectionService();
            } else {
                showVpnConsentDialog();
            }
        });
    }

    private void showVpnConsentDialog() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Network Protection Setup")
                .setMessage("AI Shield IDS uses Android's VPN-based network monitoring to inspect device traffic for cyber threats in real-time.\n\nAll AI inference and packet processing occurs 100% locally on your smartphone.")
                .setPositiveButton("Continue", (dialog, which) -> checkAndRequestVpnPermission())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void checkAndRequestVpnPermission() {
        Intent vpnIntent = VpnService.prepare(requireContext());
        if (vpnIntent != null) {
            vpnPermissionLauncher.launch(vpnIntent);
        } else {
            startProtectionService();
        }
    }

    private void startProtectionService() {
        Context ctx = requireContext();
        Intent serviceIntent = new Intent(ctx, IDSForegroundService.class);
        serviceIntent.setAction(IDSForegroundService.ACTION_START_PROTECTION);
        ContextCompat.startForegroundService(ctx, serviceIntent);

        Intent vpnServiceIntent = new Intent(ctx, IDSVpnService.class);
        vpnServiceIntent.setAction(IDSVpnService.ACTION_START_VPN);
        ctx.startService(vpnServiceIntent);

        updateProtectionUiState(true);
        Toast.makeText(ctx, "AI Shield Protection Activated", Toast.LENGTH_SHORT).show();
    }

    private void stopProtectionService() {
        Context ctx = requireContext();
        Intent serviceIntent = new Intent(ctx, IDSForegroundService.class);
        serviceIntent.setAction(IDSForegroundService.ACTION_STOP_PROTECTION);
        ctx.startService(serviceIntent);

        Intent vpnServiceIntent = new Intent(ctx, IDSVpnService.class);
        vpnServiceIntent.setAction(IDSVpnService.ACTION_STOP_VPN);
        ctx.startService(vpnServiceIntent);

        updateProtectionUiState(false);
        Toast.makeText(ctx, "Protection Service Stopped", Toast.LENGTH_SHORT).show();
    }

    private void updateProtectionUiState(boolean active) {
        if (active) {
            tvProtectionStatus.setText("● PROTECTION ACTIVE");
            tvProtectionStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.status_safe));
            btnToggleProtection.setText("STOP PROTECTION");
            btnToggleProtection.setBackgroundTintList(ContextCompat.getColorStateList(requireContext(), R.color.threat_critical));
            tvFlowsSubtext.setText("Flows (Active)");
        } else {
            tvProtectionStatus.setText("○ PROTECTION OFF");
            tvProtectionStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.threat_high));
            btnToggleProtection.setText("START PROTECTION");
            btnToggleProtection.setBackgroundTintList(ContextCompat.getColorStateList(requireContext(), R.color.cyan_accent));
            tvFlowsSubtext.setText("Monitoring Stopped");
        }
    }

    private void setupDemoModeToggle() {
        SharedPreferences prefs = requireContext().getSharedPreferences(IDSForegroundService.PREF_NAME, Context.MODE_PRIVATE);
        boolean isDemo = prefs.getBoolean(IDSForegroundService.PREF_KEY_DEMO_MODE, false);
        cardDemoModeBanner.setVisibility(isDemo ? View.VISIBLE : View.GONE);

        btnToggleDemoMode.setOnClickListener(v -> {
            boolean currentDemo = prefs.getBoolean(IDSForegroundService.PREF_KEY_DEMO_MODE, false);
            boolean newDemoState = !currentDemo;
            prefs.edit().putBoolean(IDSForegroundService.PREF_KEY_DEMO_MODE, newDemoState).apply();

            cardDemoModeBanner.setVisibility(newDemoState ? View.VISIBLE : View.GONE);
            if (newDemoState) {
                repository.seedDemoData();
                Toast.makeText(getContext(), "DEMO MODE Activated: Populated 50 simulated flow records.", Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(getContext(), "REAL MONITORING MODE Active", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void observeLiveData() {
        repository.getTotalFlowCountLiveData().observe(getViewLifecycleOwner(), count -> {
            tvTotalPackets.setText(String.format(Locale.US, "%,d", count != null ? count : 0));
        });

        repository.getTotalThreatsCountLiveData().observe(getViewLifecycleOwner(), threats -> {
            long totalThreats = threats != null ? threats : 0;
            tvTotalIntrusions.setText(String.valueOf(totalThreats));

            long totalFlows = repository.getTotalFlowCountLiveData().getValue() != null ? repository.getTotalFlowCountLiveData().getValue() : 1;
            int healthScore = calculateHealthScore(totalFlows, totalThreats);
            progressHealthGauge.setProgress(healthScore);
            tvHealthPercentage.setText(healthScore + "%");

            if (totalThreats == 0) {
                tvNetworkStatus.setText("NETWORK STATUS: SECURE");
                tvNetworkStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.status_safe));
                tvHealthStatusText.setText("Network Health: Excellent");
            } else if (totalThreats > 5) {
                tvNetworkStatus.setText("NETWORK STATUS: CRITICAL");
                tvNetworkStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.threat_critical));
                tvHealthStatusText.setText("Network Health: Critical Risk");
            } else {
                tvNetworkStatus.setText("NETWORK STATUS: WARNING");
                tvNetworkStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.threat_high));
                tvHealthStatusText.setText("Network Health: Attention Needed");
            }
        });

        repository.getCriticalThreatsCountLiveData().observe(getViewLifecycleOwner(), criticals -> {
            tvCriticalThreats.setText(String.valueOf(criticals != null ? criticals : 0));
        });

        repository.getRecentThreatsLiveData(5).observe(getViewLifecycleOwner(), list -> {
            if (list != null) {
                adapter.setItems(list);
            }
        });
    }

    private int calculateHealthScore(long totalFlows, long totalThreats) {
        if (totalFlows == 0) return 100;
        float threatRatio = (float) totalThreats / Math.max(1, totalFlows);
        int score = (int) (100 - (threatRatio * 400 + totalThreats * 3));
        return Math.max(10, Math.min(100, score));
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
        String info = "Source Endpoint: " + record.getSrcIp() + ":" + record.getSrcPort() +
                "\nDestination Endpoint: " + record.getDstIp() + ":" + record.getDstPort() +
                "\nProtocol: " + record.getProtocol() +
                "\nFlow Packet Size: " + (record.getPacketSize() / 1024) + " KB" +
                "\nOn-Device AI Confidence: " + String.format(Locale.US, "%.1f", record.getConfidence()) + "%" +
                "\nDetection Time: " + sdf.format(new Date(record.getTimestamp()));
        dialogDetails.setText(info);

        androidx.appcompat.app.AlertDialog dialog = new MaterialAlertDialogBuilder(getContext())
                .setView(dialogView)
                .create();

        btnCloseDialog.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }
}
