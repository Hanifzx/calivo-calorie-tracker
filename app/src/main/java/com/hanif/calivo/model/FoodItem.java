package com.hanif.calivo.model;

import com.google.gson.annotations.SerializedName;

public class FoodItem {
    @SerializedName("food_id")
    private String foodId;

    @SerializedName("food_name")
    private String foodName;

    @SerializedName("food_description")
    private String foodDescription;

    // Parsed fields (populated by parseDescription())
    private String serving = "";
    private double calories = 0;
    private double fat = 0;
    private double carbs = 0;
    private double protein = 0;
    private boolean isParsed = false;

    public FoodItem() {}

    /**
     * Parse food_description string:
     * Format: "Per 100g - Calories: 118kcal | Fat: 0.17g | Carbs: 27.88g | Protein: 1.53g"
     */
    public void parseDescription() {
        if (isParsed || foodDescription == null || foodDescription.isEmpty()) return;
        try {
            // Split on " - " to separate serving from nutrients
            String[] mainParts = foodDescription.split(" - ");
            if (mainParts.length >= 1) {
                serving = mainParts[0].trim(); // e.g. "Per 100g"
            }
            if (mainParts.length >= 2) {
                // Split nutrients by " | "
                String[] nutrients = mainParts[1].split("\\|");
                for (String nutrient : nutrients) {
                    nutrient = nutrient.trim();
                    if (nutrient.startsWith("Calories:")) {
                        String val = nutrient.replace("Calories:", "").replace("kcal", "").trim();
                        calories = parseDouble(val);
                    } else if (nutrient.startsWith("Fat:")) {
                        String val = nutrient.replace("Fat:", "").replace("g", "").trim();
                        fat = parseDouble(val);
                    } else if (nutrient.startsWith("Carbs:")) {
                        String val = nutrient.replace("Carbs:", "").replace("g", "").trim();
                        carbs = parseDouble(val);
                    } else if (nutrient.startsWith("Protein:")) {
                        String val = nutrient.replace("Protein:", "").replace("g", "").trim();
                        protein = parseDouble(val);
                    }
                }
            }
        } catch (Exception e) {
            // If parsing fails, leave defaults
        }
        isParsed = true;
    }

    private double parseDouble(String s) {
        try {
            return Double.parseDouble(s.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    // Getters
    public String getFoodId() { return foodId; }
    public String getFoodName() { return foodName; }
    public String getFoodDescription() { return foodDescription; }
    public String getServing() { if (!isParsed) parseDescription(); return serving; }
    public double getCalories() { if (!isParsed) parseDescription(); return calories; }
    public double getFat() { if (!isParsed) parseDescription(); return fat; }
    public double getCarbs() { if (!isParsed) parseDescription(); return carbs; }
    public double getProtein() { if (!isParsed) parseDescription(); return protein; }
}
