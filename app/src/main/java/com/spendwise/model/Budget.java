package com.spendwise.model;
public class Budget {
    private Long id; private String category; private double limitAmount; private int month; private int year;
    public Budget() {}
    public Budget(String category, double limitAmount, int month, int year) {
        this.category=category; this.limitAmount=limitAmount; this.month=month; this.year=year;
    }
    public Long getId() { return id; } public void setId(Long id) { this.id=id; }
    public String getCategory() { return category; } public void setCategory(String c) { this.category=c; }
    public double getLimitAmount() { return limitAmount; } public void setLimitAmount(double l) { this.limitAmount=l; }
    public int getMonth() { return month; } public void setMonth(int m) { this.month=m; }
    public int getYear() { return year; } public void setYear(int y) { this.year=y; }
}
