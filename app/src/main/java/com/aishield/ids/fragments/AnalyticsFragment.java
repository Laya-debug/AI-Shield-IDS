package com.aishield.ids.fragments;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.aishield.ids.R;
import com.aishield.ids.data.local.entities.ThreatEntity;
import com.aishield.ids.data.local.entities.TrafficEntity;
import com.aishield.ids.repository.LocalDetectionRepository;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class AnalyticsFragment extends Fragment {

    private TextView tvAvgConfidence, tvHighestThreatLevel;
    private PieChart pieChartTraffic;
    private BarChart barChartAttacks;
    private LineChart lineChartTrend;
    private LocalDetectionRepository repository;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_analytics, container, false);

        repository = LocalDetectionRepository.getInstance(requireContext());

        tvAvgConfidence = view.findViewById(R.id.tvAvgConfidence);
        tvHighestThreatLevel = view.findViewById(R.id.tvHighestThreatLevel);
        pieChartTraffic = view.findViewById(R.id.pieChartTraffic);
        barChartAttacks = view.findViewById(R.id.barChartAttacks);
        lineChartTrend = view.findViewById(R.id.lineChartTrend);

        observeAnalyticsData();
        return view;
    }

    private void observeAnalyticsData() {
        repository.getAllTrafficLiveData().observe(getViewLifecycleOwner(), trafficList -> {
            repository.getAllThreatsLiveData().observe(getViewLifecycleOwner(), threatList -> {
                if (trafficList != null && threatList != null) {
                    updateAnalyticsUi(trafficList, threatList);
                }
            });
        });

        repository.getAverageConfidenceLiveData().observe(getViewLifecycleOwner(), avg -> {
            if (avg != null && tvAvgConfidence != null) {
                tvAvgConfidence.setText(String.format(Locale.US, "%.1f%%", avg));
            }
        });
    }

    private void updateAnalyticsUi(List<TrafficEntity> trafficList, List<ThreatEntity> threatList) {
        long normalCount = trafficList.stream().filter(t -> "NORMAL".equalsIgnoreCase(t.getStatus())).count();
        long maliciousCount = trafficList.size() - normalCount;

        if (threatList.isEmpty()) {
            if (tvHighestThreatLevel != null) tvHighestThreatLevel.setText("LOW");
        } else {
            boolean hasCritical = threatList.stream().anyMatch(t -> "CRITICAL".equalsIgnoreCase(t.getThreatLevel()));
            boolean hasHigh = threatList.stream().anyMatch(t -> "HIGH".equalsIgnoreCase(t.getThreatLevel()));
            if (tvHighestThreatLevel != null) {
                tvHighestThreatLevel.setText(hasCritical ? "CRITICAL" : (hasHigh ? "HIGH" : "MEDIUM"));
            }
        }

        setupPieChart(normalCount, maliciousCount);
        setupBarChart(threatList);
        setupLineChart(threatList);
    }

    private void setupPieChart(long normal, long malicious) {
        if (pieChartTraffic == null) return;
        List<PieEntry> entries = new ArrayList<>();
        entries.add(new PieEntry(normal > 0 ? normal : 1, "Normal Traffic"));
        entries.add(new PieEntry(malicious > 0 ? malicious : 0, "Malicious Traffic"));

        PieDataSet dataSet = new PieDataSet(entries, "");
        int colorSafe = ContextCompat.getColor(requireContext(), R.color.status_safe);
        int colorCritical = ContextCompat.getColor(requireContext(), R.color.threat_critical);
        dataSet.setColors(new int[]{colorSafe, colorCritical});
        dataSet.setValueTextColor(Color.WHITE);
        dataSet.setValueTextSize(12f);

        PieData data = new PieData(dataSet);
        pieChartTraffic.setData(data);
        pieChartTraffic.setHoleColor(ContextCompat.getColor(requireContext(), R.color.surface_cyber_card));
        pieChartTraffic.setTransparentCircleRadius(0f);
        pieChartTraffic.setHoleRadius(50f);
        pieChartTraffic.getDescription().setEnabled(false);
        pieChartTraffic.getLegend().setTextColor(Color.WHITE);
        pieChartTraffic.animateY(800);
        pieChartTraffic.invalidate();
    }

    private void setupBarChart(List<ThreatEntity> threatList) {
        if (barChartAttacks == null) return;

        Map<String, Integer> categoryCounts = new HashMap<>();
        categoryCounts.put("DDoS", 0);
        categoryCounts.put("SQLi", 0);
        categoryCounts.put("XSS", 0);
        categoryCounts.put("Scan", 0);
        categoryCounts.put("Brute", 0);

        for (ThreatEntity t : threatList) {
            String type = t.getAttackType();
            if (type.contains("DDoS")) categoryCounts.put("DDoS", categoryCounts.get("DDoS") + 1);
            else if (type.contains("SQL")) categoryCounts.put("SQLi", categoryCounts.get("SQLi") + 1);
            else if (type.contains("XSS")) categoryCounts.put("XSS", categoryCounts.get("XSS") + 1);
            else if (type.contains("Scan")) categoryCounts.put("Scan", categoryCounts.get("Scan") + 1);
            else categoryCounts.put("Brute", categoryCounts.get("Brute") + 1);
        }

        List<BarEntry> entries = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        int idx = 0;
        for (Map.Entry<String, Integer> entry : categoryCounts.entrySet()) {
            entries.add(new BarEntry(idx, entry.getValue()));
            labels.add(entry.getKey());
            idx++;
        }

        BarDataSet dataSet = new BarDataSet(entries, "Attacks");
        dataSet.setColor(ContextCompat.getColor(requireContext(), R.color.cyan_accent));
        dataSet.setValueTextColor(Color.WHITE);
        dataSet.setValueTextSize(10f);

        BarData data = new BarData(dataSet);
        barChartAttacks.setData(data);
        barChartAttacks.getDescription().setEnabled(false);
        barChartAttacks.getLegend().setEnabled(false);

        XAxis xAxis = barChartAttacks.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setTextColor(Color.WHITE);
        xAxis.setGranularity(1f);

        barChartAttacks.getAxisLeft().setTextColor(Color.WHITE);
        barChartAttacks.getAxisRight().setEnabled(false);
        barChartAttacks.animateY(800);
        barChartAttacks.invalidate();
    }

    private void setupLineChart(List<ThreatEntity> threatList) {
        if (lineChartTrend == null) return;
        List<Entry> entries = new ArrayList<>();
        if (threatList.isEmpty()) {
            for (int i = 1; i <= 7; i++) entries.add(new Entry(i, 0));
        } else {
            for (int i = 0; i < Math.min(7, threatList.size()); i++) {
                entries.add(new Entry(i + 1, (float) (threatList.get(i).getConfidence() / 10.0)));
            }
        }

        LineDataSet dataSet = new LineDataSet(entries, "Threat Trend");
        dataSet.setColor(ContextCompat.getColor(requireContext(), R.color.threat_critical));
        dataSet.setCircleColor(ContextCompat.getColor(requireContext(), R.color.cyan_bright));
        dataSet.setLineWidth(2.5f);
        dataSet.setCircleRadius(4f);
        dataSet.setValueTextColor(Color.WHITE);

        LineData data = new LineData(dataSet);
        lineChartTrend.setData(data);
        lineChartTrend.getDescription().setEnabled(false);
        lineChartTrend.getLegend().setTextColor(Color.WHITE);

        lineChartTrend.getXAxis().setTextColor(Color.WHITE);
        lineChartTrend.getAxisLeft().setTextColor(Color.WHITE);
        lineChartTrend.getAxisRight().setEnabled(false);
        lineChartTrend.animateX(800);
        lineChartTrend.invalidate();
    }
}
