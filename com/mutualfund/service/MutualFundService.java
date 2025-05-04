package com.mutualfund.service;

import com.mutualfund.dao.MutualFundDAO;
import com.mutualfund.model.MutualFund;

import java.util.List;

public class MutualFundService {

    private MutualFundDAO mutualFundDAO;

    public MutualFundService() {
        mutualFundDAO = new MutualFundDAO();
    }

    public List<MutualFund> getAllFunds() {
        return mutualFundDAO.getAllFunds();
    }

    public MutualFund getFundById(int fundId) {
        return mutualFundDAO.getFundById(fundId);
    }

    public boolean addFund(MutualFund fund) {
        // Validate fund data before adding
        if (!isValidFund(fund)) {
            return false;
        }
        return mutualFundDAO.addFund(fund);
    }

    public boolean updateFund(MutualFund fund) {
        // Validate fund data before updating
        if (!isValidFund(fund)) {
            return false;
        }
        return mutualFundDAO.updateFund(fund);
    }

    public boolean deleteFund(int fundId) {
        return mutualFundDAO.deleteFund(fundId);
    }

    // Validate fund data
    private boolean isValidFund(MutualFund fund) {
        if (fund == null) {
            return false;
        }

        if (fund.getFundName() == null || fund.getFundName().trim().isEmpty()) {
            return false;
        }

        if (fund.getFundCategory() == null || fund.getFundCategory().trim().isEmpty()) {
            return false;
        }

        if (fund.getRiskLevel() == null || fund.getRiskLevel().trim().isEmpty()) {
            return false;
        }

        if (fund.getNav() <= 0) {
            return false;
        }

        if (fund.getInceptionDate() == null) {
            return false;
        }

        if (fund.getFundManager() == null || fund.getFundManager().trim().isEmpty()) {
            return false;
        }

        if (fund.getExpenseRatio() < 0) {
            return false;
        }

        return true;
    }
}