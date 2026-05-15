package com.example.knowzy_domain_based.data.repository;

import android.util.Log;

import com.example.knowzy_domain_based.data.model.BaseDecision;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

public class DecisionRepository {

    private static final String TAG = "FIREBASE_REPO";

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    // 🔹 Get current user ID (fallback = guest)
    private String getUid() {
        return FirebaseAuth.getInstance().getCurrentUser() != null
                ? FirebaseAuth.getInstance().getCurrentUser().getUid()
                : "guest";
    }

    // 🔥 SAVE DECISION (FIXED + DEBUG ADDED)
    public void saveDecision(BaseDecision decision) {

        Log.d(TAG, "Saving decision...");

        db.collection("users")
                .document(getUid())
                .collection("decisions")
                .add(decision)
                .addOnSuccessListener(documentReference -> {
                    Log.d(TAG, "Saved successfully: " + documentReference.getId());
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error saving decision", e);
                });
    }

    // 🔥 GET DECISIONS (FOR RECENT CASES)
    public void getDecisions(OnResultListener listener) {

        Log.d(TAG, "Fetching decisions...");

        db.collection("users")
                .document(getUid())
                .collection("decisions")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(snapshot -> {

                    if (snapshot != null && !snapshot.isEmpty()) {

                        List<BaseDecision> list = snapshot.toObjects(BaseDecision.class);

                        Log.d(TAG, "Fetched " + list.size() + " decisions");

                        listener.onSuccess(list);

                    } else {
                        Log.d(TAG, "No decisions found");
                        listener.onSuccess(new ArrayList<>());
                    }
                })
                .addOnFailureListener(e -> {

                    Log.e(TAG, "Error fetching decisions", e);

                    listener.onFailure(
                            e.getMessage() != null ? e.getMessage() : "Unknown error"
                    );
                });
    }

    // 🔹 CALLBACK INTERFACE
    public interface OnResultListener {
        void onSuccess(List<BaseDecision> list);
        void onFailure(String error);
    }
}