package com.mutualfund.model;

import java.util.Date;

public class SystematicInvestmentPlan {
    // Frequency of SIP
    public enum Frequency {
        MONTHLY,
        QUARTERLY,
        YEARLY
    }

    // Status of SIP
    public enum Status {
        ACTIVE,
        PAUSED,
        COMPLETED,
        CANCELLED
    }

    private int sipId;
    private int userId;
    private int fundId;
    private String fundName;  // Added to store fund name from join query
    private double sipAmount;
    private Frequency frequency;
    private Date startDate;
    private Date endDate;
    private Status status;

    // Default constructor
    public SystematicInvestmentPlan() {
        this.status = Status.ACTIVE;  // Default status
    }

    // Parameterized constructor
    public SystematicInvestmentPlan(int userId, int fundId, double sipAmount,
                                    Frequency frequency, Date startDate) {
        this.userId = userId;
        this.fundId = fundId;
        this.sipAmount = sipAmount;
        this.frequency = frequency;
        this.startDate = startDate;
        this.status = Status.ACTIVE;
    }

    // Getters and Setters
    public int getSipId() {
        return sipId;
    }

    public void setSipId(int sipId) {
        this.sipId = sipId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getFundId() {
        return fundId;
    }

    public void setFundId(int fundId) {
        this.fundId = fundId;
    }

    public String getFundName() {
        return fundName;
    }

    public void setFundName(String fundName) {
        this.fundName = fundName;
    }

    public double getSipAmount() {
        return sipAmount;
    }

    public void setSipAmount(double sipAmount) {
        this.sipAmount = sipAmount;
    }

    public Frequency getFrequency() {
        return frequency;
    }

    public void setFrequency(Frequency frequency) {
        this.frequency = frequency;
    }

    public Date getStartDate() {
        return startDate;
    }

    public void setStartDate(Date startDate) {
        this.startDate = startDate;
    }

    public Date getEndDate() {
        return endDate;
    }

    public void setEndDate(Date endDate) {
        this.endDate = endDate;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    // Calculate total investment potential
    public double calculateTotalInvestmentPotential() {
        if (endDate == null) {
            return Double.MAX_VALUE;  // Indefinite SIP
        }

        long monthsBetween = calculateMonthsBetween(startDate, endDate);
        double multiplier = getFrequencyMultiplier();

        return sipAmount * monthsBetween * multiplier;
    }

    // Helper method to calculate months between dates
    private long calculateMonthsBetween(Date start, Date end) {
        long diffInMillis = end.getTime() - start.getTime();
        return diffInMillis / (30L * 24 * 60 * 60 * 1000);  // Approximate months
    }

    // Helper method to get frequency multiplier
    private double getFrequencyMultiplier() {
        switch (frequency) {
            case MONTHLY:
                return 1.0;
            case QUARTERLY:
                return 1.0 / 3;
            case YEARLY:
                return 1.0 / 12;
            default:
                return 1.0;
        }
    }

    @Override
    public String toString() {
        return String.format("SIP: %s - %s (%s)",
                fundName,
                sipAmount,
                frequency
        );
    }
}