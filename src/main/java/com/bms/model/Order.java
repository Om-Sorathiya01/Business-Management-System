package com.bms.model;

public class Order {
    private int id;
    private int customerId;
    private int productId;
    private int quantity;
    private String status;

    public Order(int id, int customerId, int productId, int quantity, String status) {
        this.id = id;
        this.customerId = customerId;
        this.productId = productId;
        this.quantity = quantity;
        this.status = status;
    }

    public int getId() { return id; }
    public int getCustomerId() { return customerId; }
    public int getProductId() { return productId; }
    public int getQuantity() { return quantity; }
    public String getStatus() { return status; }
}
