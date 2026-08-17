package com.aishield.ids.ml;

public class FeatureExtractor {

    /**
     * Extracts a normalized 10-feature vector for the AI model:
     * 0: Protocol Code (1=TCP, 2=UDP, 3=ICMP, 4=OTHER)
     * 1: Normalized Src Port (0.0 - 1.0)
     * 2: Normalized Dst Port (0.0 - 1.0)
     * 3: Normalized Flow Duration
     * 4: Forward Packet Count
     * 5: Backward Packet Count
     * 6: Normalized Packet Length Mean
     * 7: Flow Bytes per second (normalized)
     * 8: Flow Packets per second (normalized)
     * 9: SYN/Control Flag indicator
     */
    public static float[] extractFeatures(String protocol, int srcPort, int dstPort, long packetSize, long durationMs, int fwdPkts, int bwdPkts) {
        float[] features = new float[10];

        // 0: Protocol code
        if ("TCP".equalsIgnoreCase(protocol)) features[0] = 1.0f;
        else if ("UDP".equalsIgnoreCase(protocol)) features[0] = 2.0f;
        else if ("ICMP".equalsIgnoreCase(protocol)) features[0] = 3.0f;
        else features[0] = 4.0f;

        // 1 & 2: Normalized Ports
        features[1] = Math.min(1.0f, srcPort / 65535.0f);
        features[2] = Math.min(1.0f, dstPort / 65535.0f);

        // 3: Duration (sec)
        float durationSec = durationMs / 1000.0f;
        features[3] = Math.min(1.0f, durationSec / 60.0f);

        // 4 & 5: Packet Counts
        features[4] = Math.min(1.0f, fwdPkts / 1000.0f);
        features[5] = Math.min(1.0f, bwdPkts / 1000.0f);

        // 6: Packet Length Mean
        features[6] = Math.min(1.0f, packetSize / 65535.0f);

        // 7 & 8: Rate stats
        float safeDuration = Math.max(0.001f, durationSec);
        float bytesPerSec = packetSize / safeDuration;
        float pktsPerSec = (fwdPkts + bwdPkts) / safeDuration;

        features[7] = Math.min(1.0f, bytesPerSec / 1000000.0f);
        features[8] = Math.min(1.0f, pktsPerSec / 10000.0f);

        // 9: Suspicious port or high rate flag
        if (dstPort == 22 || dstPort == 23 || dstPort == 3389 || dstPort == 8080 || dstPort == 4444) {
            features[9] = 1.0f;
        } else {
            features[9] = 0.0f;
        }

        return features;
    }
}
