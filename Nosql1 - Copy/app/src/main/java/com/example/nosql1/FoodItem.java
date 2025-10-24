// FoodItem.java
package com.example.nosql1;

public class FoodItem {
    private String name;
    private String shelfLife;
    private String quantity;
    private String imageUrl;

    public FoodItem(String name, String shelfLife, String quantity, String imageUrl) {
        this.name = name;
        this.shelfLife = shelfLife;
        this.quantity = quantity;
        this.imageUrl = imageUrl;
    }

    public String getName() {
        return name;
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
