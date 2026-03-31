package com.expense.model;

import java.util.Map;

public class Expense {
    private String description;
    private double amount;
    private User paidBy;
    private Map<User, Double> split;

    public Expense(String description, double amount, User paidBy, Map<User, Double> split) {
        this.description = description;
        this.amount = amount;
        this.paidBy = paidBy;
        this.split = split;
    }

    public User getPaidBy() {
        return paidBy;
    }

    public Map<User, Double> getSplit() {
        return split;
    }
}
