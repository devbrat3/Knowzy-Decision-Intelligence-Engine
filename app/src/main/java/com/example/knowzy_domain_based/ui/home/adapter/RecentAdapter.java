package com.example.knowzy_domain_based.ui.home.adapter;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.knowzy_domain_based.R;
import com.example.knowzy_domain_based.data.model.BaseDecision;
import com.example.knowzy_domain_based.ui.result.ResultActivity;

import java.util.List;

public class RecentAdapter extends RecyclerView.Adapter<RecentAdapter.ViewHolder> {

    private final List<BaseDecision> caseList;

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

        holder.tvTitle.setText(item.getSituation());
        holder.tvStatus.setText("Risk: " + item.getRisk());
        holder.tvTime.setText(formatTime(item.getTimestamp()));

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), ResultActivity.class);
            intent.putExtra("decision", item);
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return caseList != null ? caseList.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvTitle, tvStatus, tvTime;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvTime = itemView.findViewById(R.id.tvTime);
        }
    }

    private String formatTime(long time) {
        long diff = System.currentTimeMillis() - time;

        long minutes = diff / (1000 * 60);
        if (minutes < 60) return minutes + "m ago";

        long hours = minutes / 60;
        if (hours < 24) return hours + "h ago";

        long days = hours / 24;
        return days + "d ago";
    }
}