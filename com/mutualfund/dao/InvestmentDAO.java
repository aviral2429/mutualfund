package com.mutualfund.dao;

import com.mutualfund.model.Investment;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InvestmentDAO {

    // Get investments by user ID
    public List<Investment> getInvestmentsByUserId(int userId) {
        List<Investment> investments = new ArrayList<>();
        String query = "SELECT i.*, mf.nav FROM investments i " +
                "JOIN mutual_funds mf ON i.fund_id = mf.fund_id " +
                "WHERE i.user_id = ?";

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, userId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Investment investment = new Investment();
                    investment.setInvestmentId(rs.getInt("investment_id"));
                    investment.setUserId(rs.getInt("user_id"));
                    investment.setFundId(rs.getInt("fund_id"));
                    investment.setUnits(rs.getDouble("units"));
                    investment.setPurchaseDate(rs.getDate("purchase_date"));
                    investment.setPurchaseNav(rs.getDouble("purchase_nav"));

                    // Calculate current value based on current NAV
                    double currentNav = rs.getDouble("nav");
                    investment.calculateCurrentValue(currentNav);

                    investments.add(investment);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving investments: " + e.getMessage());
        }

        return investments;
    }

    // Get investment by ID
    public Investment getInvestmentById(int investmentId) {
        Investment investment = null;
        String query = "SELECT i.*, mf.nav FROM investments i " +
                "JOIN mutual_funds mf ON i.fund_id = mf.fund_id " +
                "WHERE i.investment_id = ?";

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, investmentId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    investment = new Investment();
                    investment.setInvestmentId(rs.getInt("investment_id"));
                    investment.setUserId(rs.getInt("user_id"));
                    investment.setFundId(rs.getInt("fund_id"));
                    investment.setUnits(rs.getDouble("units"));
                    investment.setPurchaseDate(rs.getDate("purchase_date"));
                    investment.setPurchaseNav(rs.getDouble("purchase_nav"));

                    // Calculate current value based on current NAV
                    double currentNav = rs.getDouble("nav");
                    investment.calculateCurrentValue(currentNav);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving investment: " + e.getMessage());
        }

        return investment;
    }

    // Add a new investment
    public boolean addInvestment(Investment investment) {
        String query = "INSERT INTO investments (user_id, fund_id, units, purchase_date, purchase_nav) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, investment.getUserId());
            pstmt.setInt(2, investment.getFundId());
            pstmt.setDouble(3, investment.getUnits());
            pstmt.setDate(4, new java.sql.Date(investment.getPurchaseDate().getTime()));
            pstmt.setDouble(5, investment.getPurchaseNav());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        investment.setInvestmentId(generatedKeys.getInt(1));
                        return true;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error adding investment: " + e.getMessage());
        }

        return false;
    }

    // Update investment details
    public boolean updateInvestment(Investment investment) {
        String query = "UPDATE investments SET user_id = ?, fund_id = ?, units = ?, " +
                "purchase_date = ?, purchase_nav = ? WHERE investment_id = ?";

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, investment.getUserId());
            pstmt.setInt(2, investment.getFundId());
            pstmt.setDouble(3, investment.getUnits());
            pstmt.setDate(4, new java.sql.Date(investment.getPurchaseDate().getTime()));
            pstmt.setDouble(5, investment.getPurchaseNav());
            pstmt.setInt(6, investment.getInvestmentId());

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            System.err.println("Error updating investment: " + e.getMessage());
        }

        return false;
    }

    // Delete an investment
    public boolean deleteInvestment(int investmentId) {
        String query = "DELETE FROM investments WHERE investment_id = ?";

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, investmentId);

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting investment: " + e.getMessage());
        }

        return false;
    }

    // Get portfolio summary for a user
    public List<Object[]> getPortfolioSummary(int userId) {
        List<Object[]> summary = new ArrayList<>();
        String query = "SELECT mf.fund_name, mf.fund_category, mf.risk_level, " +
                "SUM(i.units) as total_units, mf.nav, " +
                "SUM(i.units) * mf.nav as current_value " +
                "FROM investments i " +
                "JOIN mutual_funds mf ON i.fund_id = mf.fund_id " +
                "WHERE i.user_id = ? " +
                "GROUP BY mf.fund_id";

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, userId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Object[] row = new Object[6];
                    row[0] = rs.getString("fund_name");
                    row[1] = rs.getString("fund_category");
                    row[2] = rs.getString("risk_level");
                    row[3] = rs.getDouble("total_units");
                    row[4] = rs.getDouble("nav");
                    row[5] = rs.getDouble("current_value");

                    summary.add(row);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving portfolio summary: " + e.getMessage());
        }

        return summary;
    }
}