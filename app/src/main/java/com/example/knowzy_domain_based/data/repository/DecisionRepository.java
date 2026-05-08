package com.example.knowzy_domain_based.data.repository;

import com.example.knowzy_domain_based.data.model.BaseDecision;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

public class DecisionRepository {

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    private String getUid() {
        return FirebaseAuth.getInstance().getCurrentUser() != null
                ? FirebaseAuth.getInstance().getCurrentUser().getUid()
                : "guest";
    }

    public void saveDecision(BaseDecision decision) {

        db.collection("users")
                .document(getUid())
                .collection("decisions")
                .add(decision);
    }

    public void getDecisions(OnResultListener listener) {

        db.collection("users")
                .document(getUid())
                .collection("decisions")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(snapshot -> {

                    if (snapshot != null && !snapshot.isEmpty()) {
                        List<BaseDecision> list = snapshot.toObjects(BaseDecision.class);
                        listener.onSuccess(list);
                    } else {
                        listener.onSuccess(new ArrayList<>());
                    }
                })
                .addOnFailureListener(e ->
                        listener.onFailure(e.getMessage()));
    }

    public interface OnResultListener {
        void onSuccess(List<BaseDecision> list);
        void onFailure(String error);
    }
}