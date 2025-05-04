package com.mutualfund.dao;

import com.mutualfund.model.MutualFund;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MutualFundDAO {

    // Get all mutual funds
    public List<MutualFund> getAllFunds() {
        List<MutualFund> funds = new ArrayList<>();
        String query = "SELECT * FROM mutual_funds";

        try (Connection conn = DBConnection.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                MutualFund fund = new MutualFund();
                fund.setFundId(rs.getInt("fund_id"));
                fund.setFundName(rs.getString("fund_name"));
                fund.setFundCategory(rs.getString("fund_category"));
                fund.setRiskLevel(rs.getString("risk_level"));
                fund.setNav(rs.getDouble("nav"));
                fund.setInceptionDate(rs.getDate("inception_date"));
                fund.setFundManager(rs.getString("fund_manager"));
                fund.setExpenseRatio(rs.getDouble("expense_ratio"));

                funds.add(fund);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving mutual funds: " + e.getMessage());
        }

        return funds;
    }

    // Get fund by ID
    public MutualFund getFundById(int fundId) {
        MutualFund fund = null;
        String query = "SELECT * FROM mutual_funds WHERE fund_id = ?";

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, fundId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    fund = new MutualFund();
                    fund.setFundId(rs.getInt("fund_id"));
                    fund.setFundName(rs.getString("fund_name"));
                    fund.setFundCategory(rs.getString("fund_category"));
                    fund.setRiskLevel(rs.getString("risk_level"));
                    fund.setNav(rs.getDouble("nav"));
                    fund.setInceptionDate(rs.getDate("inception_date"));
                    fund.setFundManager(rs.getString("fund_manager"));
                    fund.setExpenseRatio(rs.getDouble("expense_ratio"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving mutual fund: " + e.getMessage());
        }

        return fund;
    }

    // Add a new fund
    public boolean addFund(MutualFund fund) {
        String query = "INSERT INTO mutual_funds (fund_name, fund_category, risk_level, nav, " +
                "inception_date, fund_manager, expense_ratio) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, fund.getFundName());
            pstmt.setString(2, fund.getFundCategory());
            pstmt.setString(3, fund.getRiskLevel());
            pstmt.setDouble(4, fund.getNav());
            pstmt.setDate(5, new java.sql.Date(fund.getInceptionDate().getTime()));
            pstmt.setString(6, fund.getFundManager());
            pstmt.setDouble(7, fund.getExpenseRatio());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        fund.setFundId(generatedKeys.getInt(1));
                        return true;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error adding mutual fund: " + e.getMessage());
        }

        return false;
    }

    // Update fund details
    public boolean updateFund(MutualFund fund) {
        String query = "UPDATE mutual_funds SET fund_name = ?, fund_category = ?, risk_level = ?, " +
                "nav = ?, inception_date = ?, fund_manager = ?, expense_ratio = ? WHERE fund_id = ?";

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, fund.getFundName());
            pstmt.setString(2, fund.getFundCategory());
            pstmt.setString(3, fund.getRiskLevel());
            pstmt.setDouble(4, fund.getNav());
            pstmt.setDate(5, new java.sql.Date(fund.getInceptionDate().getTime()));
            pstmt.setString(6, fund.getFundManager());
            pstmt.setDouble(7, fund.getExpenseRatio());
            pstmt.setInt(8, fund.getFundId());

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            System.err.println("Error updating mutual fund: " + e.getMessage());
        }

        return false;
    }

    // Delete a fund
    public boolean deleteFund(int fundId) {
        String query = "DELETE FROM mutual_funds WHERE fund_id = ?";

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, fundId);

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting mutual fund: " + e.getMessage());
        }

        return false;
    }
}