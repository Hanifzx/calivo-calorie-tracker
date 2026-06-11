package com.hanif.calivo.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.hanif.calivo.R;
import com.hanif.calivo.model.DailyLog;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DailyLogAdapter extends RecyclerView.Adapter<DailyLogAdapter.ViewHolder> {

    public interface OnDeleteClickListener {
        void onDeleteClick(DailyLog log, int position);
    }

    public interface OnItemClickListener {
        void onItemClick(DailyLog log);
    }

    private List<DailyLog> logs;
    private final Context context;
    private final OnDeleteClickListener deleteListener;
    private OnItemClickListener itemClickListener;

    public DailyLogAdapter(Context context, List<DailyLog> logs, OnDeleteClickListener deleteListener) {
        this.context = context;
        this.logs = logs;
        this.deleteListener = deleteListener;
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.itemClickListener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_daily_log, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DailyLog log = logs.get(position);
        holder.tvFoodName.setText(log.getFoodName());

        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
        String time = sdf.format(new Date(log.getTimestamp()));
        holder.tvTime.setText(time + " • " + (int) log.getCalories() + " Kcal");

        holder.tvCalories.setText(String.valueOf((int) log.getCalories()));

        holder.itemView.setOnClickListener(v -> {
            if (itemClickListener != null) {
                itemClickListener.onItemClick(log);
            }
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (deleteListener != null) {
                deleteListener.onDeleteClick(log, holder.getAdapterPosition());
            }
        });
    }

    @Override
    public int getItemCount() {
        return logs != null ? logs.size() : 0;
    }

    public void updateLogs(List<DailyLog> newLogs) {
        this.logs = newLogs;
        notifyDataSetChanged();
    }

    public void removeItem(int position) {
        if (position >= 0 && position < logs.size()) {
            logs.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, logs.size());
        }
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvFoodName, tvTime, tvCalories;
        ImageButton btnDelete;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvFoodName = itemView.findViewById(R.id.tv_food_name);
            tvTime = itemView.findViewById(R.id.tv_time);
            tvCalories = itemView.findViewById(R.id.tv_calories);
            btnDelete = itemView.findViewById(R.id.btn_delete);
        }
    }
}
