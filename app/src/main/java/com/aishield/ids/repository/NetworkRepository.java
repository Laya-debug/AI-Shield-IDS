package com.aishield.ids.repository;

import com.aishield.ids.data.MockDataProvider;
import com.aishield.ids.models.AnalyticsSummary;
import com.aishield.ids.models.AttackRecord;
import com.aishield.ids.models.DashboardSummary;
import com.aishield.ids.models.IntrusionAlert;
import com.aishield.ids.models.NetworkTraffic;
import com.aishield.ids.models.PredictionRequest;
import com.aishield.ids.models.PredictionResponse;
import com.aishield.ids.network.ApiClient;
import com.aishield.ids.network.ApiService;

import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class NetworkRepository {

    private static NetworkRepository instance;
    private final ApiService apiService;

    // In-memory caching & state
    private final List<NetworkTraffic> trafficList = new ArrayList<>();
    private final List<AttackRecord> attackHistory = new ArrayList<>();
    private final List<IntrusionAlert> alertList = new ArrayList<>();

    public interface RepositoryCallback<T> {
        void onSuccess(T result);
        void onError(String message);
    }

    private NetworkRepository() {
        apiService = ApiClient.getApiService();
        trafficList.addAll(MockDataProvider.generateTrafficList());
        attackHistory.addAll(MockDataProvider.generateAttackHistory());
        alertList.addAll(MockDataProvider.generateAlerts());
    }

    public static synchronized NetworkRepository getInstance() {
        if (instance == null) {
            instance = new NetworkRepository();
        }
        return instance;
    }

    public void getDashboardSummary(RepositoryCallback<DashboardSummary> callback) {
        apiService.getDashboardSummary().enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<DashboardSummary> call, Response<DashboardSummary> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onSuccess(MockDataProvider.getDashboardSummary());
                }
            }

            @Override
            public void onFailure(Call<DashboardSummary> call, Throwable t) {
                callback.onSuccess(MockDataProvider.getDashboardSummary());
            }
        });
    }

    public void getLiveTraffic(RepositoryCallback<List<NetworkTraffic>> callback) {
        apiService.getLiveTraffic().enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<NetworkTraffic>> call, Response<List<NetworkTraffic>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    trafficList.clear();
                    trafficList.addAll(response.body());
                    callback.onSuccess(trafficList);
                } else {
                    callback.onSuccess(new ArrayList<>(trafficList));
                }
            }

            @Override
            public void onFailure(Call<List<NetworkTraffic>> call, Throwable t) {
                callback.onSuccess(new ArrayList<>(trafficList));
            }
        });
    }

    public void getAttackHistory(RepositoryCallback<List<AttackRecord>> callback) {
        apiService.getAttackHistory().enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<AttackRecord>> call, Response<List<AttackRecord>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    attackHistory.clear();
                    attackHistory.addAll(response.body());
                    callback.onSuccess(attackHistory);
                } else {
                    callback.onSuccess(new ArrayList<>(attackHistory));
                }
            }

            @Override
            public void onFailure(Call<List<AttackRecord>> call, Throwable t) {
                callback.onSuccess(new ArrayList<>(attackHistory));
            }
        });
    }

    public void getAlerts(RepositoryCallback<List<IntrusionAlert>> callback) {
        apiService.getAlerts().enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<IntrusionAlert>> call, Response<List<IntrusionAlert>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    alertList.clear();
                    alertList.addAll(response.body());
                    callback.onSuccess(alertList);
                } else {
                    callback.onSuccess(new ArrayList<>(alertList));
                }
            }

            @Override
            public void onFailure(Call<List<IntrusionAlert>> call, Throwable t) {
                callback.onSuccess(new ArrayList<>(alertList));
            }
        });
    }

    public void getAnalyticsSummary(RepositoryCallback<AnalyticsSummary> callback) {
        apiService.getAnalyticsReport().enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<AnalyticsSummary> call, Response<AnalyticsSummary> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onSuccess(MockDataProvider.getAnalyticsSummary());
                }
            }

            @Override
            public void onFailure(Call<AnalyticsSummary> call, Throwable t) {
                callback.onSuccess(MockDataProvider.getAnalyticsSummary());
            }
        });
    }

    public void predictTraffic(PredictionRequest request, RepositoryCallback<PredictionResponse> callback) {
        apiService.predictTraffic(request).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<PredictionResponse> call, Response<PredictionResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onSuccess(createMockPredictionResponse(request));
                }
            }

            @Override
            public void onFailure(Call<PredictionResponse> call, Throwable t) {
                callback.onSuccess(createMockPredictionResponse(request));
            }
        });
    }

    private PredictionResponse createMockPredictionResponse(PredictionRequest req) {
        return new PredictionResponse(
                "DDoS Attack",
                "Critical",
                0.978,
                req.getSourceIp() != null ? req.getSourceIp() : "185.220.101.5",
                req.getDestinationIp() != null ? req.getDestinationIp() : "192.168.1.1",
                "2026-08-06 14:32:00",
                "MALICIOUS_TRAFFIC_DETECTED"
        );
    }

    public void deleteAttackRecord(String recordId) {
        attackHistory.removeIf(record -> record.getId().equals(recordId));
    }

    public void deleteAlert(String alertId) {
        alertList.removeIf(alert -> alert.getId().equals(alertId));
    }

    public void markAlertRead(String alertId) {
        for (IntrusionAlert alert : alertList) {
            if (alert.getId().equals(alertId)) {
                alert.setRead(true);
                break;
            }
        }
    }
}
