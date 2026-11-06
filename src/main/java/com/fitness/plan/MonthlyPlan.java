package com.fitness.plan;

public class MonthlyPlan extends MembershipPlan {
    public MonthlyPlan(String id, String name, int durationMonths, double price, String description) {
        super(id, name, durationMonths, price, description);
    }

    @Override
    public String getPlanType() { return "MONTHLY"; }

    @Override
    public double getEffectivePrice() { return getPrice(); }
}
