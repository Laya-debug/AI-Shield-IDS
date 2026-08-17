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

import com.aishield.ids.R;
import com.aishield.ids.ml.ModelManager;
import com.aishield.ids.ml.PredictionEngine;
import com.aishield.ids.ml.PredictionResult;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.Locale;

public class AIPredictionFragment extends Fragment {

    private TextView tvAiAttackName, tvAiSeverityBadge, tvConfidenceValue;
    private LinearProgressIndicator progressConfidence;
    private PredictionEngine predictionEngine;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_ai_prediction, container, false);

        predictionEngine = new PredictionEngine(requireContext());

        tvAiAttackName = view.findViewById(R.id.tvAiAttackName);
        tvAiSeverityBadge = view.findViewById(R.id.tvAiSeverityBadge);
        tvConfidenceValue = view.findViewById(R.id.tvConfidenceValue);
        progressConfidence = view.findViewById(R.id.progressConfidence);
        MaterialButton btnRunPrediction = view.findViewById(R.id.btnRunPrediction);

        TextView tvModelInfo = view.findViewById(R.id.tvModelInfo);
        if (tvModelInfo != null) {
            String status = predictionEngine.getModelManager().isModelLoaded() ? "ACTIVE (ON-DEVICE TFLITE)" : "ACTIVE (HEURISTIC ENGINE)";
            String info = "AI Model: " + ModelManager.MODEL_NAME +
                    "\nStatus: " + status +
                    "\nRuntime: " + ModelManager.RUNTIME_ENGINE +
                    "\nVersion: " + ModelManager.MODEL_VERSION +
                    "\nClasses: " + String.join(", ", ModelManager.ATTACK_CLASSES);
            tvModelInfo.setText(info);
        }

        btnRunPrediction.setOnClickListener(v -> executeAiPrediction());

        // Run initial test prediction
        executeAiPrediction();

        return view;
    }

    private void executeAiPrediction() {
        String[] protocols = {"TCP", "UDP", "HTTP"};
        String proto = protocols[(int)(Math.random() * protocols.length)];
        int srcPort = 10000 + (int)(Math.random() * 50000);
        int dstPort = Math.random() > 0.5 ? 8080 : 443;
        long size = 4096 + (long)(Math.random() * 10000);

        PredictionResult result = predictionEngine.predict(proto, srcPort, dstPort, size, 1200, 45, 30);

        if (tvAiAttackName != null) tvAiAttackName.setText(result.getAttackType());
        if (tvAiSeverityBadge != null) tvAiSeverityBadge.setText(result.getThreatLevel() + " THREAT");

        int conf = (int) result.getConfidence();
        if (tvConfidenceValue != null) tvConfidenceValue.setText(String.format(Locale.US, "%.1f%%", result.getConfidence()));
        if (progressConfidence != null) progressConfidence.setProgress(conf);

        Toast.makeText(getContext(), "On-Device Inference Run Complete (" + conf + "% Confidence)", Toast.LENGTH_SHORT).show();
    }
}
