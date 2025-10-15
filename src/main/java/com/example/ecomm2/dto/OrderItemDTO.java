package com.example.ecomm2.dto;

public class OrderItemDTO {
    private String productName;
    private double productPrice;
    private int quantity;

    // Constructors
    public OrderItemDTO() {}

    public OrderItemDTO(String productName, double productPrice, int quantity) {
        this.productName = productName;
        this.productPrice = productPrice;
        this.quantity = quantity;
    }

    // Getters and Setters
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public double getProductPrice() { return productPrice; }
    public void setProductPrice(double productPrice) { this.productPrice = productPrice; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    /**
     * Calculates the total price for this order item
     */
    public double getTotalPrice() {
        return productPrice * quantity;
    }

    @Override
    public String toString() {
        return "OrderItemDTO{" +
                "productName='" + productName + '\'' +
                ", productPrice=" + productPrice +
                ", quantity=" + quantity +
                '}';
    }
}