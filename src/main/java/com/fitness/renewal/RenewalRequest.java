package com.fitness.renewal;

import java.time.LocalDate;

public class RenewalRequest {
    public static final String PENDING = "PENDING";
    public static final String APPROVED = "APPROVED";
    public static final String REJECTED = "REJECTED";

    private String id;
    private String memberId;
    private String planId;
    private LocalDate requestDate;
    private String status;

    public RenewalRequest(String id, String memberId, String planId, LocalDate requestDate, String status) {
        this.id = id;
        this.memberId = memberId;
        this.planId = planId;
        this.requestDate = requestDate;
        this.status = status;
    }

    public String getId() { return id; }
    public String getMemberId() { return memberId; }
    public String getPlanId() { return planId; }
    public void setPlanId(String planId) { this.planId = planId; }

    public LocalDate getRequestDate() { return requestDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public boolean isPending() {
        return PENDING.equals(status);
    }
}
