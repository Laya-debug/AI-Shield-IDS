package com.aishield.ids.firebase;

import com.aishield.ids.models.AttackRecord;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

public class FirebaseFirestoreManager {

    private static final String COLLECTION_ATTACKS = "attack_records";
    private FirebaseFirestore db;

    public interface FirestoreFetchCallback<T> {
        void onSuccess(List<T> data);
        void onFailure(String error);
    }

    public FirebaseFirestoreManager() {
        try {
            db = FirebaseFirestore.getInstance();
        } catch (Throwable t) {
            db = null;
        }
    }

    public interface ProfileSaveCallback {
        void onComplete(boolean success);
    }

    public void saveUserProfile(com.aishield.ids.models.UserProfile profile, ProfileSaveCallback callback) {
        if (db == null) {
            if (callback != null) callback.onComplete(true);
            return;
        }
        try {
            db.collection("user_profiles")
                    .document(profile.getUid())
                    .set(profile)
                    .addOnCompleteListener(task -> {
                        if (callback != null) callback.onComplete(task.isSuccessful());
                    });
        } catch (Throwable t) {
            if (callback != null) callback.onComplete(true);
        }
    }

    public void addAttackRecord(AttackRecord record) {
        if (db == null) return;
        try {
            db.collection(COLLECTION_ATTACKS)
                    .document(record.getId())
                    .set(record)
                    .addOnSuccessListener(aVoid -> {})
                    .addOnFailureListener(e -> {});
        } catch (Throwable ignored) {}
    }

    public void getAttackRecords(FirestoreFetchCallback<AttackRecord> callback) {
        if (db == null) {
            if (callback != null) callback.onSuccess(new ArrayList<>());
            return;
        }
        try {
            db.collection(COLLECTION_ATTACKS)
                    .orderBy("timestamp", Query.Direction.DESCENDING)
                    .get()
                    .addOnSuccessListener(queryDocumentSnapshots -> {
                        List<AttackRecord> list = new ArrayList<>();
                        for (var doc : queryDocumentSnapshots) {
                            AttackRecord record = doc.toObject(AttackRecord.class);
                            list.add(record);
                        }
                        if (callback != null) callback.onSuccess(list);
                    })
                    .addOnFailureListener(e -> {
                        if (callback != null) callback.onFailure(e.getMessage());
                    });
        } catch (Throwable t) {
            if (callback != null) callback.onSuccess(new ArrayList<>());
        }
    }
}
