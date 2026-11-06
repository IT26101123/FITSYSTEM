package com.fitness.payment;

import java.time.LocalDate;

public abstract class Payment {
    private String id;
    private String memberId;
    private String planId;
    private double amount;
    private LocalDate date;

    protected Payment(String id, String memberId, String planId, double amount, LocalDate date) {
        this.id = id;
        this.memberId = memberId;
        this.planId = planId;
        this.amount = amount;
        this.date = date;
    }

    public static Payment of(String method, String id, String memberId, String planId,
                             double amount, LocalDate date) {
        return "CARD".equalsIgnoreCase(method)
                ? new CardPayment(id, memberId, planId, amount, date)
                : new CashPayment(id, memberId, planId, amount, date);
    }

    public abstract String getMethod();

    public abstract double calculateTotal();

    public String getId() { return id; }
    public String getMemberId() { return memberId; }
    public String getPlanId() { return planId; }
    public double getAmount() { return amount; }
    public LocalDate getDate() { return date; }
}
