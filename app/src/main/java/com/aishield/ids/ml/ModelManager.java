package com.aishield.ids.ml;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.util.Log;

import org.tensorflow.lite.Interpreter;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.util.Arrays;
import java.util.List;

public class ModelManager {

    private static final String TAG = "ModelManager";
    private static final String MODEL_FILE_NAME = "models/ai_shield_model.tflite";
    
    public static final String MODEL_NAME = "AI Shield IDS On-Device Neural Model";
    public static final String MODEL_VERSION = "1.0.0-mobile";
    public static final String RUNTIME_ENGINE = "TensorFlow Lite Mobile Engine";
    
    public static final List<String> ATTACK_CLASSES = Arrays.asList(
            "Normal Traffic",
            "DDoS Attack",
            "Port Scan",
            "Brute Force",
            "SQL Injection",
            "XSS",
            "Botnet",
            "Malware"
    );

    public static final List<String> INPUT_FEATURES = Arrays.asList(
            "Protocol Code (TCP/UDP/ICMP)",
            "Source Port (Normalized)",
            "Destination Port (Normalized)",
            "Flow Duration (sec)",
            "Forward Packets Count",
            "Backward Packets Count",
            "Mean Packet Length",
            "Flow Bytes / sec",
            "Flow Packets / sec",
            "Control Flag Indicator"
    );

    private Interpreter interpreter;
    private boolean isModelLoaded = false;

    public ModelManager(Context context) {
        try {
            MappedByteBuffer tfliteModel = loadModelFile(context, MODEL_FILE_NAME);
            if (tfliteModel != null && tfliteModel.capacity() > 100) {
                Interpreter.Options options = new Interpreter.Options();
                options.setNumThreads(2);
                interpreter = new Interpreter(tfliteModel, options);
                isModelLoaded = true;
                Log.i(TAG, "TFLite Model successfully loaded into memory.");
            }
        } catch (Throwable e) {
            Log.e(TAG, "Error initializing TFLite model: " + e.getMessage());
            isModelLoaded = false;
        }
    }

    private MappedByteBuffer loadModelFile(Context context, String modelPath) {
        try (AssetFileDescriptor fileDescriptor = context.getAssets().openFd(modelPath);
             FileInputStream inputStream = new FileInputStream(fileDescriptor.getFileDescriptor())) {
            FileChannel fileChannel = inputStream.getChannel();
            long startOffset = fileDescriptor.getStartOffset();
            long declaredLength = fileDescriptor.getDeclaredLength();
            return fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength);
        } catch (IOException e) {
            Log.w(TAG, "Asset model file missing or inaccessible: " + e.getMessage());
            return null;
        }
    }

    public boolean isModelLoaded() {
        return isModelLoaded;
    }

    public Interpreter getInterpreter() {
        return interpreter;
    }

    public void close() {
        if (interpreter != null) {
            interpreter.close();
            interpreter = null;
        }
        isModelLoaded = false;
    }
}
