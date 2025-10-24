package com.example.nosql1;

class Donation {
    private String date;
    private String foodItemName;
    private String shelfLife;
    private String quantity;
    private String imageUrl;

    public Donation(String date, String foodItemName, String shelfLife, String quantity, String imageUrl) {
        this.date = date;
        this.foodItemName = foodItemName;
        this.shelfLife = shelfLife;
        this.quantity = quantity;
        this.imageUrl = imageUrl;
    }

    public String getDate() {
        return date;
    }

    public String getFoodItemName() {
        return foodItemName;
    }

    public String getShelfLife() {
        return shelfLife;
    }

    public String getQuantity() {
        return quantity;
    }

    public String getImageUrl() {
        return imageUrl;
    }
}