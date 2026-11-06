package com.fitness.payment;

import java.time.LocalDate;

public class CardPayment extends Payment {
    private static final double FEE_RATE = 0.025;

    public CardPayment(String id, String memberId, String planId, double amount, LocalDate date) {
        super(id, memberId, planId, amount, date);
    }

    @Override
    public String getMethod() { return "CARD"; }

    @Override
    public double calculateTotal() {
        return Math.round(getAmount() * (1 + FEE_RATE) * 100.0) / 100.0;
    }
}
