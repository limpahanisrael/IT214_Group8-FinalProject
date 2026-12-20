
package dao;

import database.DBConnection;
import model.Payroll;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PayrollDAO {

    // GENERATE PAYROLL FOR ONE EMPLOYEE
    public boolean generatePayroll(
            int employeeId,
            LocalDate periodStart,
            LocalDate periodEnd,
            BigDecimal deductions) {

        if (periodStart.isAfter(periodEnd)) {
            System.out.println("Invalid payroll period.");
            return false;
        }

        if (deductions == null ||
                deductions.compareTo(BigDecimal.ZERO) < 0) {
            System.out.println("Invalid deductions.");
            return false;
        }

        String attendanceSQL =
                "SELECT COALESCE(SUM(regular_hours), 0) AS regular_hours, "
                + "COALESCE(SUM(overtime_hours), 0) AS overtime_hours "
                + "FROM attendance "
                + "WHERE employee_id = ? "
                + "AND attendance_date BETWEEN ? AND ?";

        String rateSQL =
                "SELECT hourly_rate, overtime_multiplier "
                + "FROM salary_rates "
                + "WHERE employee_id = ? "
                + "AND status = 'Active' "
                + "AND effective_date <= ? "
                + "ORDER BY effective_date DESC, rate_id DESC "
                + "LIMIT 1";

        String insertSQL =
                "INSERT INTO payroll "
                + "(employee_id, period_start, period_end, "
                + "regular_hours, overtime_hours, hourly_rate, "
                + "overtime_multiplier, gross_pay, deductions, "
                + "net_pay, generated_date) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                System.out.println("Database connection failed.");
                return false;
            }

            // GET ATTENDANCE HOURS
            BigDecimal regularHours;
            BigDecimal overtimeHours;

            try (PreparedStatement pst =
                    con.prepareStatement(attendanceSQL)) {

                pst.setInt(1, employeeId);
                pst.setDate(2, Date.valueOf(periodStart));
                pst.setDate(3, Date.valueOf(periodEnd));

                try (ResultSet rs = pst.executeQuery()) {

                    if (!rs.next()) {
                        System.out.println("No attendance found.");
                        return false;
                    }

                    regularHours = rs.getBigDecimal("regular_hours");
                    overtimeHours = rs.getBigDecimal("overtime_hours");
                }
            }

            // GET LATEST APPLICABLE SALARY RATE
            BigDecimal hourlyRate;
            BigDecimal overtimeMultiplier;

            try (PreparedStatement pst =
                    con.prepareStatement(rateSQL)) {

                pst.setInt(1, employeeId);
                pst.setDate(2, Date.valueOf(periodEnd));

                try (ResultSet rs = pst.executeQuery()) {

                    if (!rs.next()) {
                        System.out.println(
                                "No active salary rate found for this period."
                        );
                        return false;
                    }

                    hourlyRate = rs.getBigDecimal("hourly_rate");
                    overtimeMultiplier =
                            rs.getBigDecimal("overtime_multiplier");
                }
            }

            // CALCULATE PAY
            BigDecimal regularPay =
                    regularHours.multiply(hourlyRate);

            BigDecimal overtimePay =
                    overtimeHours
                            .multiply(hourlyRate)
                            .multiply(overtimeMultiplier);

            BigDecimal grossPay =
                    regularPay.add(overtimePay)
                            .setScale(2, RoundingMode.HALF_UP);

            if (deductions.compareTo(grossPay) > 0) {
                System.out.println(
                        "Deductions cannot be greater than gross pay."
                );
                return false;
            }

            BigDecimal netPay =
                    grossPay.subtract(deductions)
                            .setScale(2, RoundingMode.HALF_UP);

            // SAVE PAYROLL
            try (PreparedStatement pst =
                    con.prepareStatement(insertSQL)) {

                pst.setInt(1, employeeId);
                pst.setDate(2, Date.valueOf(periodStart));
                pst.setDate(3, Date.valueOf(periodEnd));
                pst.setBigDecimal(4, regularHours);
                pst.setBigDecimal(5, overtimeHours);
                pst.setBigDecimal(6, hourlyRate);
                pst.setBigDecimal(7, overtimeMultiplier);
                pst.setBigDecimal(8, grossPay);
                pst.setBigDecimal(9, deductions);
                pst.setBigDecimal(10, netPay);
                pst.setDate(11, Date.valueOf(LocalDate.now()));

                return pst.executeUpdate() > 0;
            }

        } catch (SQLException | NullPointerException e) {
            System.out.println("Payroll generation failed.");
            e.printStackTrace();
            return false;
        }
    }

    // GET ALL PAYROLL RECORDS
    public List<Payroll> getAllPayroll() {

        List<Payroll> payrollList = new ArrayList<>();

        String sql =
                "SELECT p.*, "
                + "CONCAT(e.first_name, ' ', e.last_name) AS employee_name "
                + "FROM payroll p "
                + "JOIN employees e ON p.employee_id = e.employee_id "
                + "ORDER BY p.payroll_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                payrollList.add(mapPayroll(rs));
            }

        } catch (SQLException | NullPointerException e) {
            e.printStackTrace();
        }

        return payrollList;
    }

    // SEARCH PAYROLL BY EMPLOYEE NAME OR ID
    public List<Payroll> searchPayroll(String keyword) {

        List<Payroll> payrollList = new ArrayList<>();

        String sql =
                "SELECT p.*, "
                + "CONCAT(e.first_name, ' ', e.last_name) AS employee_name "
                + "FROM payroll p "
                + "JOIN employees e ON p.employee_id = e.employee_id "
                + "WHERE CONCAT(e.first_name, ' ', e.last_name) LIKE ? "
                + "OR CAST(p.employee_id AS CHAR) LIKE ? "
                + "ORDER BY p.payroll_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, "%" + keyword + "%");
            pst.setString(2, "%" + keyword + "%");

            try (ResultSet rs = pst.executeQuery()) {

                while (rs.next()) {
                    payrollList.add(mapPayroll(rs));
                }
            }

        } catch (SQLException | NullPointerException e) {
            e.printStackTrace();
        }

        return payrollList;
    }

    // CONVERT DATABASE ROW INTO PAYROLL OBJECT
    private Payroll mapPayroll(ResultSet rs) throws SQLException {

        Payroll payroll = new Payroll();

        payroll.setPayrollId(rs.getInt("payroll_id"));
        payroll.setEmployeeId(rs.getInt("employee_id"));
        payroll.setEmployeeName(rs.getString("employee_name"));

        payroll.setPeriodStart(
                rs.getDate("period_start").toLocalDate());

        payroll.setPeriodEnd(
                rs.getDate("period_end").toLocalDate());

        payroll.setRegularHours(
                rs.getBigDecimal("regular_hours"));

        payroll.setOvertimeHours(
                rs.getBigDecimal("overtime_hours"));

        payroll.setHourlyRate(
                rs.getBigDecimal("hourly_rate"));

        payroll.setOvertimeMultiplier(
                rs.getBigDecimal("overtime_multiplier"));

        payroll.setGrossPay(
                rs.getBigDecimal("gross_pay"));

        payroll.setDeductions(
                rs.getBigDecimal("deductions"));

        payroll.setNetPay(
                rs.getBigDecimal("net_pay"));

        payroll.setGeneratedDate(
                rs.getDate("generated_date").toLocalDate());

        return payroll;
    }
}
