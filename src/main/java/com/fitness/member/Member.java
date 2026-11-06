package com.fitness.member;

import java.time.LocalDate;

public abstract class Member {
    private String id;
    private String name;
    private String phone;
    private String planId;
    private LocalDate joinDate;
    private LocalDate lastRenewalDate;
    private LocalDate expiryDate;

    protected Member(String id, String name, String phone, String planId,
                     LocalDate joinDate, LocalDate lastRenewalDate, LocalDate expiryDate) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.planId = planId;
        this.joinDate = joinDate;
        this.lastRenewalDate = lastRenewalDate;
        this.expiryDate = expiryDate;
    }

    public static Member of(String type, String id, String name, String phone, String planId,
                            LocalDate joinDate, LocalDate lastRenewalDate, LocalDate expiryDate) {
        return "PREMIUM".equalsIgnoreCase(type)
                ? new PremiumMember(id, name, phone, planId, joinDate, lastRenewalDate, expiryDate)
                : new RegularMember(id, name, phone, planId, joinDate, lastRenewalDate, expiryDate);
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getPhone() { return phone; }

    public abstract String getMemberType();

    public abstract double getDiscountRate();

    public boolean isActive() {
        return expiryDate != null && !expiryDate.isBefore(LocalDate.now());
    }

    public String getPlanId() { return planId; }
    public void setPlanId(String planId) { this.planId = planId; }

    public LocalDate getJoinDate() { return joinDate; }
    public LocalDate getLastRenewalDate() { return lastRenewalDate; }
    public void setLastRenewalDate(LocalDate lastRenewalDate) { this.lastRenewalDate = lastRenewalDate; }

    public LocalDate getExpiryDate() { return expiryDate; }
    public void setExpiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; }
}
