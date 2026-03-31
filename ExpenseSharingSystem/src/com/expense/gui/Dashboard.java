// 🚀 FINAL ULTIMATE VERSION: LOGIN + DASHBOARD + ANALYTICS + GRAPH

package com.expense.gui;

import com.expense.model.*;
import com.expense.service.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;

// ================= LOGIN SCREEN =================
class LoginPage extends JFrame {

    public LoginPage() {
        setTitle("Login");
        setSize(300, 200);
        setLayout(new GridLayout(3, 2));

        JTextField userField = new JTextField();
        JPasswordField passField = new JPasswordField();
        JButton loginBtn = new JButton("Login");

        add(new JLabel("Username:"));
        add(userField);
        add(new JLabel("Password:"));
        add(passField);
        add(new JLabel());
        add(loginBtn);

        loginBtn.addActionListener(e -> {
            String u = userField.getText();
            String p = new String(passField.getPassword());

            if (u.equals("admin") && p.equals("1234")) {
                new Dashboard();
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid login");
            }
        });

        setVisible(true);
    }
}

// ================= DASHBOARD =================
public class Dashboard extends JFrame {

    private ExpenseService service = new ExpenseService();
    private java.util.List<User> users = new ArrayList<>();
    private int userId = 1;
    private JTextArea outputArea;

    public Dashboard() {
        setTitle("📊 Expense Dashboard");
        setSize(700, 550);
        setLayout(new BorderLayout());

        JPanel top = new JPanel();
        JButton addUser = new JButton("Add User");
        JButton addExp = new JButton("Add Expense");
        JButton showBal = new JButton("Balances");
        JButton graph = new JButton("Graph");
        JButton analytics = new JButton("Analytics");

        top.add(addUser);
        top.add(addExp);
        top.add(showBal);
        top.add(graph);
        top.add(analytics);

        add(top, BorderLayout.NORTH);

        outputArea = new JTextArea();
        add(new JScrollPane(outputArea), BorderLayout.CENTER);

        // ADD USER
        addUser.addActionListener(e -> {
            String name = JOptionPane.showInputDialog("Enter name");
            users.add(new User(userId++, name));
        });

        // ADD EXPENSE
        addExp.addActionListener(e -> {
            double amt = Double.parseDouble(JOptionPane.showInputDialog("Amount"));

            User paidBy = (User) JOptionPane.showInputDialog(null, "Who paid",
                    "Select", JOptionPane.QUESTION_MESSAGE, null,
                    users.toArray(), users.get(0));

            Map<User, Double> split = new HashMap<>();
            for (User u : users) {
                double val = Double.parseDouble(JOptionPane.showInputDialog("Amount for " + u.getName()));
                split.put(u, val);
            }

            service.addExpense(new Expense("Exp", amt, paidBy, split));
        });

        // BALANCES
        showBal.addActionListener(e -> {
            outputArea.setText("\n--- BALANCES ---\n");
            for (User u1 : service.getBalanceSheet().keySet()) {
                for (User u2 : service.getBalanceSheet().get(u1).keySet()) {
                    double amt = service.getBalanceSheet().get(u1).get(u2);
                    if (amt > 0)
                        outputArea.append(u1.getName() + " owes " + u2.getName() + " ₹" + amt + "\n");
                }
            }
        });

        // GRAPH
        graph.addActionListener(e -> new GraphView(service.getBalanceSheet()));

        // ANALYTICS
        analytics.addActionListener(e -> new AnalyticsView(service.getBalanceSheet()));

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setVisible(true);
    }

    public static void main(String[] args) {
        new LoginPage();
    }
}

// ================= GRAPH =================
class GraphView extends JFrame {
    Map<User, Map<User, Double>> data;

    GraphView(Map<User, Map<User, Double>> data) {
        this.data = data;
        setTitle("Graph");
        setSize(600, 500);
        add(new GraphPanel());
        setVisible(true);
    }

    class GraphPanel extends JPanel {
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Set<User> all = new HashSet<>();
            for (User u : data.keySet()) {
                all.add(u);
                all.addAll(data.get(u).keySet());
            }

            java.util.List<User> list = new ArrayList<>(all);
            Map<User, Point> pos = new HashMap<>();

            int cx = getWidth()/2, cy = getHeight()/2, r = 150;

            for (int i=0;i<list.size();i++){
                double ang = 2*Math.PI*i/list.size();
                pos.put(list.get(i), new Point((int)(cx+r*Math.cos(ang)), (int)(cy+r*Math.sin(ang))));
            }

            for (User u1:data.keySet()){
                for(User u2:data.get(u1).keySet()){
                    double amt=data.get(u1).get(u2);
                    if(amt>0){
                        Point p1=pos.get(u1), p2=pos.get(u2);
                        if(p1!=null && p2!=null){
                            g.drawLine(p1.x,p1.y,p2.x,p2.y);
                            g.drawString("₹"+amt,(p1.x+p2.x)/2,(p1.y+p2.y)/2);
                        }
                    }
                }
            }

            for(User u:list){
                Point p=pos.get(u);
                g.fillOval(p.x-10,p.y-10,20,20);
                g.drawString(u.getName(),p.x-10,p.y-15);
            }
        }
    }
}

// ================= ANALYTICS (BAR CHART) =================
class AnalyticsView extends JFrame {

    Map<User, Double> totals = new HashMap<>();

    AnalyticsView(Map<User, Map<User, Double>> data) {
        for (User u : data.keySet()) {
            double sum = 0;
            for (double v : data.get(u).values()) sum += v;
            totals.put(u, sum);
        }

        setTitle("Analytics");
        setSize(600, 400);
        add(new ChartPanel());
        setVisible(true);
    }

    class ChartPanel extends JPanel {
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            int w = getWidth();
            int h = getHeight();
            int barW = w / totals.size();

            int max = 1;
            for (double v : totals.values()) if (v > max) max = (int) v;

            int i = 0;
            for (User u : totals.keySet()) {
                int val = totals.get(u).intValue();
                int bh = (int)((double)val/max*(h-100));

                int x = i*barW+20;
                int y = h-bh-50;

                g.fillRect(x,y,barW-40,bh);
                g.drawString(u.getName(),x,h-30);
                g.drawString("₹"+val,x,y-5);
                i++;
            }
        }
    }
}

