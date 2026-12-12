package com.mutualfund.model;

import java.util.Date;

public class Investment {
    private int investmentId;
    private int userId;
    private int fundId;
    private double units;
    private Date purchaseDate;
    private double purchaseNav;

    // New fields for enhanced investment tracking
    private String fundName;
    private double currentNav;
    private double currentValue;
    private double returns;

    // Performance tracking fields
    private Double oneYearReturn;
    private Double threeYearReturn;
    private Double fiveYearReturn;

    // Default constructor
    public Investment() {
    }

    // Parameterized constructor
    public Investment(int investmentId, int userId, int fundId, double units,
                      Date purchaseDate, double purchaseNav) {
        this.investmentId = investmentId;
        this.userId = userId;
        this.fundId = fundId;
        this.units = units;
        this.purchaseDate = purchaseDate;
        this.purchaseNav = purchaseNav;
    }

    // Getters and Setters
    public int getInvestmentId() {
        return investmentId;
    }

    public void setInvestmentId(int investmentId) {
        this.investmentId = investmentId;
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

    public double getUnits() {
        return units;
    }

    public void setUnits(double units) {
        this.units = units;
    }

    public Date getPurchaseDate() {
        return purchaseDate;
    }

    public void setPurchaseDate(Date purchaseDate) {
        this.purchaseDate = purchaseDate;
    }

    public double getPurchaseNav() {
        return purchaseNav;
    }

    public void setPurchaseNav(double purchaseNav) {
        this.purchaseNav = purchaseNav;
    }

    public String getFundName() {
        return fundName;
    }

    public void setFundName(String fundName) {
        this.fundName = fundName;
    }

    public double getCurrentNav() {
        return currentNav;
    }

    public void setCurrentNav(double currentNav) {
        this.currentNav = currentNav;
    }

    public double getCurrentValue() {
        return currentValue;
    }

    public void setCurrentValue(double currentValue) {
        this.currentValue = currentValue;
    }

    public double getReturns() {
        return returns;
    }

    public void setReturns(double returns) {
        this.returns = returns;
    }

    public Double getOneYearReturn() {
        return oneYearReturn;
    }

    public void setOneYearReturn(Double oneYearReturn) {
        this.oneYearReturn = oneYearReturn;
    }

    public Double getThreeYearReturn() {
        return threeYearReturn;
    }

    public void setThreeYearReturn(Double threeYearReturn) {
        this.threeYearReturn = threeYearReturn;
    }

    public Double getFiveYearReturn() {
        return fiveYearReturn;
    }

    public void setFiveYearReturn(Double fiveYearReturn) {
        this.fiveYearReturn = fiveYearReturn;
    }

    // Calculate the current value based on the current NAV
    public void calculateCurrentValue(double currentNav) {
        this.currentNav = currentNav;
        this.currentValue = units * currentNav;
    }

    // Calculate returns percentage
    public double calculateReturns(double currentNav) {
        calculateCurrentValue(currentNav);
        this.returns = purchaseNav == 0 ? 0 : ((currentNav - purchaseNav) / purchaseNav) * 100;
        return this.returns;
    }

    @Override
    public String toString() {
        return fundName + " (" + units + " units)";
    }
}