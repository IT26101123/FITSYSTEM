package com.fitness.plan;

public class AnnualPlan extends MembershipPlan {
    private static final double DISCOUNT = 0.15;

    public AnnualPlan(String id, String name, double price, String description) {
        super(id, name, 12, price, description);
    }

    @Override
    public String getPlanType() { return "ANNUAL"; }

    @Override
    public double getEffectivePrice() {
        return Math.round(getPrice() * (1 - DISCOUNT) * 100.0) / 100.0;
    }
}
