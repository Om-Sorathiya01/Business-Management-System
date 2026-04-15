package com.bms.model;

import java.sql.Timestamp;

public class Instruction {
    private int id;
    private String message;
    private Timestamp createdAt;

    public Instruction(int id, String message, Timestamp createdAt) {
        this.id = id;
        this.message = message;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public String getMessage() { return message; }
    public Timestamp getCreatedAt() { return createdAt; }
}
