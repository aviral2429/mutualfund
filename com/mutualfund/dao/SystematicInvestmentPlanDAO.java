package com.mutualfund.dao;

import com.mutualfund.model.SystematicInvestmentPlan;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SystematicInvestmentPlanDAO {

    // Add a new SIP
    public boolean addSIP(SystematicInvestmentPlan sip) {
        String query = "INSERT INTO systematic_investment_plans " +
                "(user_id, fund_id, sip_amount, frequency, start_date, end_date, status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, sip.getUserId());
            pstmt.setInt(2, sip.getFundId());
            pstmt.setDouble(3, sip.getSipAmount());
            pstmt.setString(4, sip.getFrequency().toString());
            pstmt.setDate(5, new java.sql.Date(sip.getStartDate().getTime()));

            if (sip.getEndDate() != null) {
                pstmt.setDate(6, new java.sql.Date(sip.getEndDate().getTime()));
            } else {
                pstmt.setNull(6, Types.DATE);
            }

            pstmt.setString(7, sip.getStatus().toString());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        sip.setSipId(generatedKeys.getInt(1));
                        return true;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error adding SIP: " + e.getMessage());
        }

        return false;
    }

    // Get SIPs for a specific user
    public List<SystematicInvestmentPlan> getSIPsByUserId(int userId) {
        List<SystematicInvestmentPlan> sips = new ArrayList<>();
        String query = "SELECT sip.*, mf.fund_name " +
                "FROM systematic_investment_plans sip " +
                "JOIN mutual_funds mf ON sip.fund_id = mf.fund_id " +
                "WHERE sip.user_id = ?";

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, userId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    SystematicInvestmentPlan sip = new SystematicInvestmentPlan();
                    sip.setSipId(rs.getInt("sip_id"));
                    sip.setUserId(rs.getInt("user_id"));
                    sip.setFundId(rs.getInt("fund_id"));
                    sip.setFundName(rs.getString("fund_name"));
                    sip.setSipAmount(rs.getDouble("sip_amount"));
                    sip.setFrequency(SystematicInvestmentPlan.Frequency.valueOf(rs.getString("frequency")));
                    sip.setStartDate(rs.getDate("start_date"));
                    sip.setEndDate(rs.getDate("end_date"));
                    sip.setStatus(SystematicInvestmentPlan.Status.valueOf(rs.getString("status")));

                    sips.add(sip);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving SIPs: " + e.getMessage());
        }

        return sips;
    }

    // Update an existing SIP
    public boolean updateSIP(SystematicInvestmentPlan sip) {
        String query = "UPDATE systematic_investment_plans " +
                "SET fund_id = ?, sip_amount = ?, frequency = ?, " +
                "start_date = ?, end_date = ?, status = ? " +
                "WHERE sip_id = ?";

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, sip.getFundId());
            pstmt.setDouble(2, sip.getSipAmount());
            pstmt.setString(3, sip.getFrequency().toString());
            pstmt.setDate(4, new java.sql.Date(sip.getStartDate().getTime()));

            if (sip.getEndDate() != null) {
                pstmt.setDate(5, new java.sql.Date(sip.getEndDate().getTime()));
            } else {
                pstmt.setNull(5, Types.DATE);
            }

            pstmt.setString(6, sip.getStatus().toString());
            pstmt.setInt(7, sip.getSipId());

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            System.err.println("Error updating SIP: " + e.getMessage());
            return false;
        }
    }

    // Delete a SIP
    public boolean deleteSIP(int sipId) {
        String query = "DELETE FROM systematic_investment_plans WHERE sip_id = ?";

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, sipId);

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            System.err.println("Error deleting SIP: " + e.getMessage());
            return false;
        }
    }

    // Process SIP for a given user (typically used in a scheduled job)
    public void processSIP(int userId) {
        Connection conn = null;
        try {
            conn = DBConnection.getInstance().getConnection();
            conn.setAutoCommit(false);

            // Get active SIPs for the user
            String sipQuery = "SELECT sip_id, fund_id, sip_amount, frequency " +
                    "FROM systematic_investment_plans " +
                    "WHERE user_id = ? AND status = 'ACTIVE'";

            try (PreparedStatement sipStmt = conn.prepareStatement(sipQuery)) {
                sipStmt.setInt(1, userId);

                try (ResultSet rs = sipStmt.executeQuery()) {
                    while (rs.next()) {
                        int sipId = rs.getInt("sip_id");
                        int fundId = rs.getInt("fund_id");
                        double sipAmount = rs.getDouble("sip_amount");
                        String frequency = rs.getString("frequency");

                        // Get current fund NAV
                        double currentNav = getCurrentFundNAV(conn, fundId);

                        // Calculate units
                        double units = sipAmount / currentNav;

                        // Insert investment
                        insertSIPInvestment(conn, userId, fundId, units, currentNav);

                        // Log transaction
                        logSIPTransaction(conn, userId, fundId, units, currentNav);
                    }
                }
            }

            // Commit transaction
            conn.commit();
        } catch (SQLException e) {
            // Rollback on error
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    System.err.println("Error rolling back SIP processing: " + ex.getMessage());
                }
            }
            System.err.println("Error processing SIP: " + e.getMessage());
        } finally {
            // Reset auto-commit
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException e) {
                    System.err.println("Error resetting auto-commit: " + e.getMessage());
                }
            }
        }
    }

    // Helper method to get current fund NAV
    private double getCurrentFundNAV(Connection conn, int fundId) throws SQLException {
        String navQuery = "SELECT nav FROM mutual_funds WHERE fund_id = ?";

        try (PreparedStatement navStmt = conn.prepareStatement(navQuery)) {
            navStmt.setInt(1, fundId);

            try (ResultSet rs = navStmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("nav");
                }
            }
        }

        throw new SQLException("Could not retrieve NAV for fund ID: " + fundId);
    }

    // Insert investment from SIP
    private void insertSIPInvestment(Connection conn, int userId, int fundId,
                                     double units, double nav) throws SQLException {
        String investmentQuery = "INSERT INTO investments " +
                "(user_id, fund_id, units, purchase_date, purchase_nav) " +
                "VALUES (?, ?, ?, CURRENT_DATE(), ?)";

        try (PreparedStatement investStmt = conn.prepareStatement(investmentQuery)) {
            investStmt.setInt(1, userId);
            investStmt.setInt(2, fundId);
            investStmt.setDouble(3, units);
            investStmt.setDouble(4, nav);

            investStmt.executeUpdate();
        }
    }

    // Log SIP transaction
    private void logSIPTransaction(Connection conn, int userId, int fundId,
                                   double units, double nav) throws SQLException {
        String transactionQuery = "INSERT INTO transactions " +
                "(user_id, fund_id, transaction_type, units, nav, total_amount) " +
                "VALUES (?, ?, 'SIP', ?, ?, ?)";

        try (PreparedStatement transStmt = conn.prepareStatement(transactionQuery)) {
            transStmt.setInt(1, userId);
            transStmt.setInt(2, fundId);
            transStmt.setDouble(3, units);
            transStmt.setDouble(4, nav);
            transStmt.setDouble(5, units * nav);

            transStmt.executeUpdate();
        }
    }
}