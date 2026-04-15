package com.bms.model;

import java.time.LocalDateTime;

public class Payment {
    private int id;
    private int orderId;
    private int customerId;
    private double amount;
    private String status; // PAID, PENDING
    private String method; // CARD, UPI, CASH
    private LocalDateTime paidAt;

    public Payment(int id, int orderId, int customerId, double amount,
                   String status, String method, LocalDateTime paidAt) {
        this.id = id;
        this.orderId = orderId;
        this.customerId = customerId;
        this.amount = amount;
        this.status = status;
        this.method = method;
        this.paidAt = paidAt;
    }

    public int getId()            { return id; }
    public int getOrderId()       { return orderId; }
    public int getCustomerId()    { return customerId; }
    public double getAmount()     { return amount; }
    public String getStatus()     { return status; }
    public String getMethod()     { return method; }
    public LocalDateTime getPaidAt() { return paidAt; }
}