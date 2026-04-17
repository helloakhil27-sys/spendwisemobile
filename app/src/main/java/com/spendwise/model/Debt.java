package com.spendwise.model;

public class Debt {
    private Long id;
    private String name;
    private double amount;
    private String type;
    private String dueDate;
    private String notes;
    private boolean settled;

    public Debt() {}
    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public String getName() { return name; } public void setName(String n) { this.name = n; }
    public double getAmount() { return amount; } public void setAmount(double a) { this.amount = a; }
    public String getType() { return type; } public void setType(String t) { this.type = t; }
    public String getDueDate() { return dueDate; } public void setDueDate(String d) { this.dueDate = d; }
    public String getNotes() { return notes; } public void setNotes(String n) { this.notes = n; }
    public boolean isSettled() { return settled; } public void setSettled(boolean s) { this.settled = s; }
}
