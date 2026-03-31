package com.expense.main;

import com.expense.model.*;
import com.expense.service.*;

import javax.swing.*;
import java.awt.*;
import java.util.*;

public class Main {
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        ExpenseService service = new ExpenseService();

        System.out.println("Enter number of users (max 10): ");
        int n = sc.nextInt();
        sc.nextLine();

        if (n > 10) {
            System.out.println("Limit exceeded! Setting to 10 users.");
            n = 10;
        }

        ArrayList<User> users = new ArrayList<>();

        // Create users
        for (int i = 0; i < n; i++) {
            System.out.println("Enter name of user " + (i + 1) + ": ");
            String name = sc.nextLine();
            users.add(new User(i + 1, name));
        }

        // Add expense
        System.out.println("Enter total expense amount: ");
        double amount = sc.nextDouble();

        System.out.println("Select who paid (enter number 1 to " + n + "):");
        for (int i = 0; i < users.size(); i++) {
            System.out.println((i + 1) + ". " + users.get(i).getName());
        }

        int payerIndex = sc.nextInt() - 1;
        User paidBy = users.get(payerIndex);

        Map<User, Double> split = new HashMap<>();

        System.out.println("Enter how much each user owes:");
        for (User u : users) {
            System.out.print(u.getName() + ": ");
            double val = sc.nextDouble();
            split.put(u, val);
        }

        Expense expense = new Expense("Custom Expense", amount, paidBy, split);
        service.addExpense(expense);

        System.out.println("\n---- BALANCES ----");
        service.showBalances();

        // Calculate net debt
        Map<User, Double> netDebt = new HashMap<>();
        for (User u : users) netDebt.put(u, 0.0);

        for (User u1 : service.getBalanceSheet().keySet()) {
            for (User u2 : service.getBalanceSheet().get(u1).keySet()) {
                double amt = service.getBalanceSheet().get(u1).get(u2);
                netDebt.put(u1, netDebt.get(u1) + amt);
            }
        }

        // Show bar chart
        SwingUtilities.invokeLater(() -> new BarChart(netDebt));
    }
}

// BAR CHART CLASS
class BarChart extends JFrame {

    Map<User, Double> data;

    BarChart(Map<User, Double> data) {
        this.data = data;
        setTitle("Debt Bar Chart");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        add(new ChartPanel());
        setVisible(true);
    }

    class ChartPanel extends JPanel {
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            int width = getWidth();
            int height = getHeight();

            int barWidth = width / data.size();
            int max = 1;

            for (double v : data.values()) {
                if (v > max) max = (int) v;
            }

            int i = 0;
            for (User user : data.keySet()) {
                int value = data.get(user).intValue();
                int barHeight = (int) ((double) value / max * (height - 100));

                int x = i * barWidth + 20;
                int y = height - barHeight - 50;

                g.fillRect(x, y, barWidth - 40, barHeight);
                g.drawString(user.getName(), x, height - 30);
                g.drawString("₹" + value, x, y - 5);

                i++;
            }
        }
    }
}

