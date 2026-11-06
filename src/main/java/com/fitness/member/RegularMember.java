package com.fitness.member;

import java.time.LocalDate;

public class RegularMember extends Member {
    public RegularMember(String id, String name, String phone, String planId,
                         LocalDate joinDate, LocalDate lastRenewalDate, LocalDate expiryDate) {
        super(id, name, phone, planId, joinDate, lastRenewalDate, expiryDate);
    }

    @Override
    public String getMemberType() { return "REGULAR"; }

    @Override
    public double getDiscountRate() { return 0.0; }
}
