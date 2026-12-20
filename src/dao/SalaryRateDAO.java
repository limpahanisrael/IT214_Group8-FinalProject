
package dao;

import database.DBConnection;
import model.SalaryRate;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SalaryRateDAO {

    // ADD SALARY RATE
    public boolean addSalaryRate(SalaryRate rate) {

        String sql = "INSERT INTO salary_rates "
                + "(employee_id, hourly_rate, overtime_multiplier, "
                + "effective_date, status) VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, rate.getEmployeeId());
            pst.setBigDecimal(2, rate.getHourlyRate());
            pst.setBigDecimal(3, rate.getOvertimeMultiplier());
            pst.setDate(4, Date.valueOf(rate.getEffectiveDate()));
            pst.setString(5, rate.getStatus());

            return pst.executeUpdate() > 0;

        } catch (SQLException | NullPointerException e) {
            e.printStackTrace();
            return false;
        }
    }

    // GET ALL SALARY RATES
    public List<SalaryRate> getAllSalaryRates() {

        List<SalaryRate> rates = new ArrayList<>();

        String sql = "SELECT sr.*, "
                + "CONCAT(e.first_name, ' ', e.last_name) AS employee_name "
                + "FROM salary_rates sr "
                + "JOIN employees e ON sr.employee_id = e.employee_id "
                + "ORDER BY sr.rate_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {

                SalaryRate rate = new SalaryRate();

                rate.setRateId(rs.getInt("rate_id"));
                rate.setEmployeeId(rs.getInt("employee_id"));
                rate.setEmployeeName(rs.getString("employee_name"));
                rate.setHourlyRate(rs.getBigDecimal("hourly_rate"));
                rate.setOvertimeMultiplier(
                        rs.getBigDecimal("overtime_multiplier"));
                rate.setEffectiveDate(
                        rs.getDate("effective_date").toLocalDate());
                rate.setStatus(rs.getString("status"));

                rates.add(rate);
            }

        } catch (SQLException | NullPointerException e) {
            e.printStackTrace();
        }

        return rates;
    }

    // UPDATE SALARY RATE
    public boolean updateSalaryRate(SalaryRate rate) {

        String sql = "UPDATE salary_rates SET employee_id=?, "
                + "hourly_rate=?, overtime_multiplier=?, "
                + "effective_date=?, status=? WHERE rate_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, rate.getEmployeeId());
            pst.setBigDecimal(2, rate.getHourlyRate());
            pst.setBigDecimal(3, rate.getOvertimeMultiplier());
            pst.setDate(4, Date.valueOf(rate.getEffectiveDate()));
            pst.setString(5, rate.getStatus());
            pst.setInt(6, rate.getRateId());

            return pst.executeUpdate() > 0;

        } catch (SQLException | NullPointerException e) {
            e.printStackTrace();
            return false;
        }
    }

    // DELETE SALARY RATE
    public boolean deleteSalaryRate(int rateId) {

        String sql = "DELETE FROM salary_rates WHERE rate_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, rateId);

            return pst.executeUpdate() > 0;

        } catch (SQLException | NullPointerException e) {
            e.printStackTrace();
            return false;
        }
    }

    // SEARCH SALARY RATE
    public List<SalaryRate> searchSalaryRate(String keyword) {

        List<SalaryRate> rates = new ArrayList<>();

        String sql = "SELECT sr.*, "
                + "CONCAT(e.first_name, ' ', e.last_name) AS employee_name "
                + "FROM salary_rates sr "
                + "JOIN employees e ON sr.employee_id = e.employee_id "
                + "WHERE CONCAT(e.first_name, ' ', e.last_name) LIKE ? "
                + "OR CAST(sr.employee_id AS CHAR) LIKE ? "
                + "ORDER BY sr.rate_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, "%" + keyword + "%");
            pst.setString(2, "%" + keyword + "%");

            try (ResultSet rs = pst.executeQuery()) {

                while (rs.next()) {

                    SalaryRate rate = new SalaryRate();

                    rate.setRateId(rs.getInt("rate_id"));
                    rate.setEmployeeId(rs.getInt("employee_id"));
                    rate.setEmployeeName(rs.getString("employee_name"));
                    rate.setHourlyRate(rs.getBigDecimal("hourly_rate"));
                    rate.setOvertimeMultiplier(
                            rs.getBigDecimal("overtime_multiplier"));
                    rate.setEffectiveDate(
                            rs.getDate("effective_date").toLocalDate());
                    rate.setStatus(rs.getString("status"));

                    rates.add(rate);
                }
            }

        } catch (SQLException | NullPointerException e) {
            e.printStackTrace();
        }

        return rates;
    }
}

