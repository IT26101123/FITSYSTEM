package com.fitness.plan;

public abstract class MembershipPlan {
    private String id;
    private String name;
    private int durationMonths;
    private double price;
    private String description;

    protected MembershipPlan(String id, String name, int durationMonths, double price, String description) {
        this.id = id;
        this.name = name;
        this.durationMonths = durationMonths;
        this.price = price;
        this.description = description;
    }

    public static MembershipPlan of(String type, String id, String name, int durationMonths,
                                    double price, String description) {
        return "ANNUAL".equalsIgnoreCase(type)
                ? new AnnualPlan(id, name, price, description)
                : new MonthlyPlan(id, name, durationMonths, price, description);
    }

    public abstract String getPlanType();

    public abstract double getEffectivePrice();

    public String getId() { return id; }
    public String getName() { return name; }
    public int getDurationMonths() { return durationMonths; }
    public double getPrice() { return price; }
    public String getDescription() { return description; }
}
