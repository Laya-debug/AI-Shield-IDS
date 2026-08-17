package com.aishield.ids.network;

import com.aishield.ids.models.AnalyticsSummary;
import com.aishield.ids.models.AttackRecord;
import com.aishield.ids.models.DashboardSummary;
import com.aishield.ids.models.IntrusionAlert;
import com.aishield.ids.models.NetworkTraffic;
import com.aishield.ids.models.PredictionRequest;
import com.aishield.ids.models.PredictionResponse;

import java.util.List;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;

public interface ApiService {

    @GET("dashboard")
    Call<DashboardSummary> getDashboardSummary();

    @GET("traffic")
    Call<List<NetworkTraffic>> getLiveTraffic();

    @GET("history")
    Call<List<AttackRecord>> getAttackHistory();

    @GET("alerts")
    Call<List<IntrusionAlert>> getAlerts();

    @GET("reports")
    Call<AnalyticsSummary> getAnalyticsReport();

    @POST("prediction")
    Call<PredictionResponse> predictTraffic(@Body PredictionRequest request);
}
