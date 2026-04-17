package com.spendwise.model;

public class Transaction {
    private Long id;
    private String title;
    private double amount;
    private String category;
    private String tag;
    private String date;
    private String notes;
    private String type = "Transaction";

    public Transaction() {}
    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; } public void setTitle(String t) { this.title = t; }
    public double getAmount() { return amount; } public void setAmount(double a) { this.amount = a; }
    public String getCategory() { return category; } public void setCategory(String c) { this.category = c; }
    public String getTag() { return tag; } public void setTag(String t) { this.tag = t; }
    public String getDate() { return date; } public void setDate(String d) { this.date = d; }
    public String getNotes() { return notes; } public void setNotes(String n) { this.notes = n; }
    public String getType() { return type; } public void setType(String t) { this.type = t; }
}
