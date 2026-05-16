package com.learningassistant.app.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.learningassistant.app.R;
import com.learningassistant.app.models.HistoryItem;

import java.util.List;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder> {

    private List<HistoryItem> historyItems;
    private Context context;

    public HistoryAdapter(Context context, List<HistoryItem> historyItems) {
        this.context = context;
        this.historyItems = historyItems;
    }

    @NonNull
    @Override
    public HistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_history, parent, false);
        return new HistoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HistoryViewHolder holder, int position) {
        HistoryItem item = historyItems.get(position);

        holder.questionNumber.setText((position + 1) + ". Question " + (position + 1));
        holder.questionText.setText(item.getQuestionText());
        holder.answerText.setText("Your answer: " + item.getUserAnswer());

        // Set icon based on correctness
        if (item.isCorrect()) {
            holder.answerStatusIcon.setImageResource(R.drawable.ic_check_green);
        } else {
            holder.answerStatusIcon.setImageResource(R.drawable.ic_close_red);
        }

        // Format timestamp
        String timeAgo = getTimeAgo(item.getTimestamp());
        holder.timestamp.setText(timeAgo);
    }

    @Override
    public int getItemCount() {
        return historyItems.size();
    }

    private String getTimeAgo(long timestamp) {
        long now = System.currentTimeMillis();
        long diff = now - timestamp;

        long seconds = diff / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;
        long days = hours / 24;

        if (days > 0) return days + " day" + (days > 1 ? "s" : "") + " ago";
        if (hours > 0) return hours + " hour" + (hours > 1 ? "s" : "") + " ago";
        if (minutes > 0) return minutes + " minute" + (minutes > 1 ? "s" : "") + " ago";
        return "Just now";
    }

    static class HistoryViewHolder extends RecyclerView.ViewHolder {
        TextView questionNumber, questionText, answerText, timestamp;
        ImageView answerStatusIcon;

        public HistoryViewHolder(@NonNull View itemView) {
            super(itemView);
            questionNumber = itemView.findViewById(R.id.questionNumber);
            questionText = itemView.findViewById(R.id.questionText);
            answerText = itemView.findViewById(R.id.answerText);
            answerStatusIcon = itemView.findViewById(R.id.answerStatusIcon);
            timestamp = itemView.findViewById(R.id.timestamp);
        }
    }
}