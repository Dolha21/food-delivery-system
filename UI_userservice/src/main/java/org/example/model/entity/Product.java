package org.example.model.entity;

public class Product {
    private int id;
    private String name;
    private double price;
    private int restaurantId;

    public Product(int id, String name, double price, int restaurantId) {
        this.id = id; this.name = name; this.price = price; this.restaurantId = restaurantId;
    }
    public int getId() { return id; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public int getRestaurantId() { return restaurantId; }
    @Override public String toString() { return name + " - $" + price; }
}