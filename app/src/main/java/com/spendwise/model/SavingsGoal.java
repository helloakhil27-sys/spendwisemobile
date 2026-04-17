package com.spendwise.model;

public class SavingsGoal {

    private long id;
    private String name;
    private double targetAmount;
    private double savedAmount;

    public SavingsGoal() {}

    public SavingsGoal(String name, double targetAmount) {
        this.name = name;
        this.targetAmount = targetAmount;
        this.savedAmount = 0;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getTargetAmount() {
        return targetAmount;
    }

    public void setTargetAmount(double targetAmount) {
        this.targetAmount = targetAmount;
    }

    public double getSavedAmount() {
        return savedAmount;
    }

    public void setSavedAmount(double savedAmount) {
        this.savedAmount = savedAmount;
    }

    public int getProgressPercent() {
        if (targetAmount == 0) return 0;
        return (int) Math.min((savedAmount / targetAmount) * 100, 100);
    }
}