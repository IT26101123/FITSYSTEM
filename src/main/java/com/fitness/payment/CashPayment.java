package com.fitness.payment;

import java.time.LocalDate;

public class CashPayment extends Payment {
    public CashPayment(String id, String memberId, String planId, double amount, LocalDate date) {
        super(id, memberId, planId, amount, date);
    }

    @Override
    public String getMethod() { return "CASH"; }

    @Override
    public double calculateTotal() { return getAmount(); }
}
