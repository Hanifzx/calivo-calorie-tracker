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
import com.hanif.calivo.model.FoodItem;

import java.util.List;

public class FoodSearchAdapter extends RecyclerView.Adapter<FoodSearchAdapter.ViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(FoodItem item);
    }

    private List<FoodItem> foods;
    private final Context context;
    private final OnItemClickListener clickListener;

    public FoodSearchAdapter(Context context, List<FoodItem> foods, OnItemClickListener clickListener) {
        this.context = context;
        this.foods = foods;
        this.clickListener = clickListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_food_search, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        FoodItem item = foods.get(position);
        // Trigger parsing of food_description
        item.parseDescription();

        holder.tvFoodName.setText(item.getFoodName());

        // Build subtitle: "Per 100g • 165 Kcal"
        String serving = item.getServing().isEmpty() ? "Per 100g" : item.getServing();
        String subtitle = serving + " • " + (int) item.getCalories() + " Kcal";
        holder.tvSubtitle.setText(subtitle);

        // Click on add button or whole row opens detail
        View.OnClickListener onClickListener = v -> {
            if (clickListener != null) {
                clickListener.onItemClick(item);
            }
        };
        holder.btnAdd.setOnClickListener(onClickListener);
        holder.itemView.setOnClickListener(onClickListener);
    }

    @Override
    public int getItemCount() {
        return foods != null ? foods.size() : 0;
    }

    public void updateData(List<FoodItem> newFoods) {
        this.foods = newFoods;
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvFoodName, tvSubtitle;
        ImageButton btnAdd;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvFoodName = itemView.findViewById(R.id.tv_food_name);
            tvSubtitle = itemView.findViewById(R.id.tv_subtitle);
            btnAdd = itemView.findViewById(R.id.btn_add);
        }
    }
}
