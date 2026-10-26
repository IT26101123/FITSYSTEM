package com.fitness.member;

import java.time.LocalDate;

public class PremiumMember extends Member {
    public PremiumMember(String id, String name, String phone, String planId,
                         LocalDate joinDate, LocalDate lastRenewalDate, LocalDate expiryDate) {
        super(id, name, phone, planId, joinDate, lastRenewalDate, expiryDate);
    }

    @Override
    public String getMemberType() { return "PREMIUM"; }

    @Override
    public double getDiscountRate() { return 0.10; }
}
