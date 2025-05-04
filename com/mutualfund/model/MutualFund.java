package com.mutualfund.model;

import java.util.Date;

public class MutualFund {
    private int fundId;
    private String fundName;
    private String fundCategory;
    private String riskLevel;
    private double nav;
    private Date inceptionDate;
    private String fundManager;
    private double expenseRatio;

    // Default constructor
    public MutualFund() {
    }

    // Parameterized constructor
    public MutualFund(int fundId, String fundName, String fundCategory, String riskLevel,
                      double nav, Date inceptionDate, String fundManager, double expenseRatio) {
        this.fundId = fundId;
        this.fundName = fundName;
        this.fundCategory = fundCategory;
        this.riskLevel = riskLevel;
        this.nav = nav;
        this.inceptionDate = inceptionDate;
        this.fundManager = fundManager;
        this.expenseRatio = expenseRatio;
    }

    // Getters and Setters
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

    public String getFundCategory() {
        return fundCategory;
    }

    public void setFundCategory(String fundCategory) {
        this.fundCategory = fundCategory;
    }

    public String getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(String riskLevel) {
        this.riskLevel = riskLevel;
    }

    public double getNav() {
        return nav;
    }

    public void setNav(double nav) {
        this.nav = nav;
    }

    public Date getInceptionDate() {
        return inceptionDate;
    }

    public void setInceptionDate(Date inceptionDate) {
        this.inceptionDate = inceptionDate;
    }

    public String getFundManager() {
        return fundManager;
    }

    public void setFundManager(String fundManager) {
        this.fundManager = fundManager;
    }

    public double getExpenseRatio() {
        return expenseRatio;
    }

    public void setExpenseRatio(double expenseRatio) {
        this.expenseRatio = expenseRatio;
    }

    @Override
    public String toString() {
        return fundName + " (" + fundCategory + ")";
    }
}