package com.mutualfund.service;

import com.mutualfund.dao.SystematicInvestmentPlanDAO;
import com.mutualfund.model.SystematicInvestmentPlan;

import java.util.List;

public class SystematicInvestmentPlanService {
    private SystematicInvestmentPlanDAO sipDAO;

    public SystematicInvestmentPlanService() {
        this.sipDAO = new SystematicInvestmentPlanDAO();
    }

    // Create a new SIP
    public boolean createSIP(SystematicInvestmentPlan sip) {
        // Validate SIP details
        if (!validateSIP(sip)) {
            return false;
        }

        return sipDAO.addSIP(sip);
    }

    // Get all SIPs for a user
    public List<SystematicInvestmentPlan> getUserSIPs(int userId) {
        return sipDAO.getSIPsByUserId(userId);
    }

    // Update an existing SIP
    public boolean updateSIP(SystematicInvestmentPlan sip) {
        // Validate SIP details
        if (!validateSIP(sip)) {
            return false;
        }

        return sipDAO.updateSIP(sip);
    }

    // Cancel a SIP
    public boolean cancelSIP(int sipId) {
        // First, retrieve the SIP
        SystematicInvestmentPlan sip = findSIPById(sipId);

        if (sip == null) {
            return false;
        }

        // Update status to cancelled
        sip.setStatus(SystematicInvestmentPlan.Status.CANCELLED);

        return sipDAO.updateSIP(sip);
    }

    // Pause a SIP
    public boolean pauseSIP(int sipId) {
        // First, retrieve the SIP
        SystematicInvestmentPlan sip = findSIPById(sipId);

        if (sip == null) {
            return false;
        }

        // Update status to paused
        sip.setStatus(SystematicInvestmentPlan.Status.PAUSED);

        return sipDAO.updateSIP(sip);
    }

    // Resume a paused SIP
    public boolean resumeSIP(int sipId) {
        // First, retrieve the SIP
        SystematicInvestmentPlan sip = findSIPById(sipId);

        if (sip == null) {
            return false;
        }

        // Update status to active
        sip.setStatus(SystematicInvestmentPlan.Status.ACTIVE);

        return sipDAO.updateSIP(sip);
    }

    // Find a specific SIP by ID
    private SystematicInvestmentPlan findSIPById(int sipId) {
        // In a real-world scenario, you'd want to add a method to the DAO
        // to retrieve a single SIP by ID
        List<SystematicInvestmentPlan> userSIPs = getUserSIPs(sipId);

        return userSIPs.stream()
                .filter(sip -> sip.getSipId() == sipId)
                .findFirst()
                .orElse(null);
    }

    // Validate SIP details
    private boolean validateSIP(SystematicInvestmentPlan sip) {
        // Check basic fields
        if (sip.getUserId() <= 0 || sip.getFundId() <= 0) {
            return false;
        }

        // Check SIP amount
        if (sip.getSipAmount() <= 0) {
            return false;
        }

        // Check start date
        if (sip.getStartDate() == null) {
            return false;
        }

        // Check end date if provided
        if (sip.getEndDate() != null &&
                sip.getEndDate().before(sip.getStartDate())) {
            return false;
        }

        // Validate frequency
        if (sip.getFrequency() == null) {
            return false;
        }

        // Additional custom validation can be added here
        return true;
    }

    // Process SIPs for a specific user (called by a scheduled job)
    public void processSIPsForUser(int userId) {
        sipDAO.processSIP(userId);
    }
}