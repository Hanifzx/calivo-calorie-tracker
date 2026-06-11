package com.hanif.calivo.model;

public class DailyLog {
    private int id;
    private String foodName;
    private String servingDesc;
    private double calories;
    private double protein;
    private double carbs;
    private double fat;
    private long timestamp;

    public DailyLog() {}

    public DailyLog(String foodName, String servingDesc, double calories, double protein, double carbs, double fat) {
        this.foodName = foodName;
        this.servingDesc = servingDesc;
        this.calories = calories;
        this.protein = protein;
        this.carbs = carbs;
        this.fat = fat;
        this.timestamp = System.currentTimeMillis();
    }

    // Getters
    public int getId() { return id; }
    public String getFoodName() { return foodName; }
    public String getServingDesc() { return servingDesc; }
    public double getCalories() { return calories; }
    public double getProtein() { return protein; }
    public double getCarbs() { return carbs; }
    public double getFat() { return fat; }
    public long getTimestamp() { return timestamp; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setFoodName(String foodName) { this.foodName = foodName; }
    public void setServingDesc(String servingDesc) { this.servingDesc = servingDesc; }
    public void setCalories(double calories) { this.calories = calories; }
    public void setProtein(double protein) { this.protein = protein; }
    public void setCarbs(double carbs) { this.carbs = carbs; }
    public void setFat(double fat) { this.fat = fat; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
