package com.example.knowzy_domain_based.ui.home.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.knowzy_domain_based.R;
import com.example.knowzy_domain_based.data.model.BaseDecision;

import java.util.List;

public class RecentAdapter extends RecyclerView.Adapter<RecentAdapter.ViewHolder> {

    private final List<BaseDecision> caseList;

    // 🔥 CLICK LISTENER
    public interface OnItemClickListener {
        void onItemClick(BaseDecision decision);
    }

    private OnItemClickListener listener;

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public RecentAdapter(List<BaseDecision> caseList) {
        this.caseList = caseList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_recent_case, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        BaseDecision item = caseList.get(position);
        if (item == null) return;

        // 🔹 TITLE
        holder.tvTitle.setText(safe(item.getSituation()));

        // 🔹 STATUS (Risk + Confidence)
        String risk = safe(item.getRisk());
        double confidence = item.getConfidence();
        holder.tvStatus.setText(risk + " • " + (int) (confidence * 100) + "%");

        // 🔹 TIME
        holder.tvTime.setText(formatTime(item.getTimestamp()));

        // 🔹 RISK BADGE
        holder.tvRisk.setText(risk.toUpperCase());
        setRiskStyle(holder.tvRisk, risk);

        // 🔹 CLICK HANDLING (FIXED)
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return caseList != null ? caseList.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvTitle, tvStatus, tvTime, tvRisk;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvTime = itemView.findViewById(R.id.tvTime);
            tvRisk = itemView.findViewById(R.id.tvRisk);
        }
    }

    // 🔹 SAFE TEXT
    private String safe(String text) {
        return text == null ? "N/A" : text;
    }

    // 🔹 TIME FORMAT
    private String formatTime(long time) {

        long diff = System.currentTimeMillis() - time;

        long minutes = diff / (1000 * 60);
        if (minutes < 1) return "Just now";
        if (minutes < 60) return minutes + "m ago";

        long hours = minutes / 60;
        if (hours < 24) return hours + "h ago";

        long days = hours / 24;
        return days + "d ago";
    }

    // 🔹 RISK STYLE
    private void setRiskStyle(TextView view, String risk) {

        if (risk == null) return;

        switch (risk.toLowerCase()) {

            case "high":
                view.setBackgroundResource(R.drawable.bg_emergency_gradient);
                view.setTextColor(0xFFFFFFFF);
                break;

            case "medium":
                view.setBackgroundResource(R.drawable.bg_button_white);
                view.setTextColor(0xFFB45309);
                break;

            case "low":
                view.setBackgroundResource(R.drawable.bg_button_white);
                view.setTextColor(0xFF15803D);
                break;

            default:
                view.setBackgroundResource(R.drawable.bg_glass_card);
                view.setTextColor(0xFFFFFFFF);
                break;
        }
    }
}