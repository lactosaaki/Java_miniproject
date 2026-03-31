package com.expense.service;

import com.expense.model.User;
import com.expense.model.Expense;

import java.util.HashMap;
import java.util.Map;

public class ExpenseService {

    private Map<User, Map<User, Double>> balanceSheet = new HashMap<>();

    public void addExpense(Expense expense) {
        User paidBy = expense.getPaidBy();

        for (Map.Entry<User, Double> entry : expense.getSplit().entrySet()) {
            User user = entry.getKey();
            double amount = entry.getValue();

            if (user != paidBy) {
                balanceSheet.putIfAbsent(user, new HashMap<>());
                Map<User, Double> userBalance = balanceSheet.get(user);

                userBalance.put(paidBy,
                        userBalance.getOrDefault(paidBy, 0.0) + amount);
            }
        }
    }

    public void showBalances() {
        for (User user : balanceSheet.keySet()) {
            for (User paidTo : balanceSheet.get(user).keySet()) {
                double amount = balanceSheet.get(user).get(paidTo);

                if (amount > 0) {
                    System.out.println(user.getName() + " owes " +
                            paidTo.getName() + " ₹" + amount);
                }
            }
        }
    }
    public Map<User, Map<User, Double>> getBalanceSheet() {
        return balanceSheet;

    }
}
