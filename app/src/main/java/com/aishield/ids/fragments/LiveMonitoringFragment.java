package com.aishield.ids.fragments;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.aishield.ids.R;
import com.aishield.ids.adapters.TrafficAdapter;
import com.aishield.ids.data.local.entities.TrafficEntity;
import com.aishield.ids.repository.LocalDetectionRepository;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class LiveMonitoringFragment extends Fragment {

    private TextInputEditText etSearchTraffic;
    private SwipeRefreshLayout swipeRefresh;
    private RecyclerView rvLiveTraffic;
    private TrafficAdapter adapter;
    private LocalDetectionRepository repository;
    private List<TrafficEntity> fullList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_live_monitoring, container, false);

        repository = LocalDetectionRepository.getInstance(requireContext());

        etSearchTraffic = view.findViewById(R.id.etSearchTraffic);
        swipeRefresh = view.findViewById(R.id.swipeRefreshTraffic);
        rvLiveTraffic = view.findViewById(R.id.rvLiveTraffic);
        ImageButton btnRefreshTraffic = view.findViewById(R.id.btnRefreshTraffic);
        ChipGroup chipGroupProtocol = view.findViewById(R.id.chipGroupProtocol);

        rvLiveTraffic.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new TrafficAdapter();
        rvLiveTraffic.setAdapter(adapter);

        swipeRefresh.setOnRefreshListener(this::observeTrafficData);
        btnRefreshTraffic.setOnClickListener(v -> {
            swipeRefresh.setRefreshing(true);
            observeTrafficData();
            swipeRefresh.setRefreshing(false);
        });

        if (etSearchTraffic != null) {
            etSearchTraffic.addTextChangedListener(new TextWatcher() {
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

        if (chipGroupProtocol != null) {
            chipGroupProtocol.setOnCheckedStateChangeListener((group, checkedIds) -> applyFilters());
        }

        observeTrafficData();
        return view;
    }

    private void observeTrafficData() {
        repository.getAllTrafficLiveData().observe(getViewLifecycleOwner(), list -> {
            swipeRefresh.setRefreshing(false);
            if (list != null) {
                fullList = list;
                applyFilters();
            }
        });
    }

    private void applyFilters() {
        String query = (etSearchTraffic != null && etSearchTraffic.getText() != null)
                ? etSearchTraffic.getText().toString().trim().toLowerCase() : "";

        List<TrafficEntity> filtered = fullList.stream().filter(traffic -> {
            return query.isEmpty() ||
                    traffic.getSrcIp().toLowerCase().contains(query) ||
                    traffic.getDstIp().toLowerCase().contains(query) ||
                    traffic.getProtocol().toLowerCase().contains(query) ||
                    traffic.getAttackType().toLowerCase().contains(query) ||
                    traffic.getStatus().toLowerCase().contains(query);
        }).collect(Collectors.toList());

        adapter.setItems(filtered);
    }
}
