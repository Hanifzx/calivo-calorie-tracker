package com.hanif.calivo.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class FoodSearchResponse {
    @SerializedName("foods")
    private Foods foods;

    public Foods getFoods() { return foods; }

    public static class Foods {
        @SerializedName("food")
        private List<FoodItem> food;

        public List<FoodItem> getFood() { return food; }
    }
}
