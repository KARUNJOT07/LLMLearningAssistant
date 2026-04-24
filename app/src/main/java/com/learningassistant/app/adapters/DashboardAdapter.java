package com.learningassistant.app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.learningassistant.app.R;
import com.learningassistant.app.models.Quiz;
import java.util.List;

public class DashboardAdapter extends RecyclerView.Adapter<DashboardAdapter.ViewHolder> {

    public interface OnQuizClickListener { void onClick(Quiz quiz); }

    private final List<Quiz>          quizList;
    private final OnQuizClickListener listener;
    private int lastPos = -1;

    public DashboardAdapter(List<Quiz> quizList, OnQuizClickListener listener) {
        this.quizList = quizList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_quiz_card, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Quiz quiz = quizList.get(position);
        holder.tvTitle.setText(quiz.getTitle());
        holder.tvDesc.setText(quiz.getDescription());
        holder.tvTag.setText("📚 " + quiz.getTopicTag());
        holder.tvQuestionCount.setText(quiz.getQuestions().size() + " questions");
        holder.itemView.setOnClickListener(v -> listener.onClick(quiz));

        // Staggered enter animation
        if (position > lastPos) {
            holder.itemView.startAnimation(
                    AnimationUtils.loadAnimation(holder.itemView.getContext(), R.anim.slide_up));
            lastPos = position;
        }
    }

    @Override
    public int getItemCount() { return quizList.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDesc, tvTag, tvQuestionCount;
        ViewHolder(@NonNull View v) {
            super(v);
            tvTitle         = v.findViewById(R.id.tv_quiz_title);
            tvDesc          = v.findViewById(R.id.tv_quiz_desc);
            tvTag           = v.findViewById(R.id.tv_quiz_tag);
            tvQuestionCount = v.findViewById(R.id.tv_question_count);
        }
    }
}
