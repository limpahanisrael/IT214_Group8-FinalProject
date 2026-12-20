
package dao;

import database.DBConnection;
import model.Attendance;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Date;
import java.sql.Time;
import java.util.ArrayList;
import java.util.List;

public class AttendanceDAO {

    // 1. ADD ATTENDANCE
    public boolean addAttendance(Attendance attendance) {

        String sql = "INSERT INTO attendance "
                + "(employee_id, attendance_date, time_in, time_out, "
                + "regular_hours, overtime_hours, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, attendance.getEmployeeId());
            pst.setDate(2, Date.valueOf(
                    attendance.getAttendanceDate()));

            pst.setTime(3, Time.valueOf(attendance.getTimeIn()));
            pst.setTime(4, Time.valueOf(attendance.getTimeOut()));

            pst.setDouble(5, attendance.getRegularHours());
            pst.setDouble(6, attendance.getOvertimeHours());
            pst.setString(7, attendance.getStatus());

            return pst.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Add Attendance Error: "
                    + e.getMessage());
            return false;
        }
    }

    // 2. GET ALL ATTENDANCE
    public List<Attendance> getAllAttendance() {

        List<Attendance> list = new ArrayList<>();

        String sql = "SELECT a.*, "
                + "CONCAT(e.first_name, ' ', e.last_name) AS employee_name "
                + "FROM attendance a "
                + "JOIN employees e ON a.employee_id = e.employee_id "
                + "ORDER BY a.attendance_date DESC";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {

                Attendance a = new Attendance();

                a.setAttendanceId(rs.getInt("attendance_id"));
                a.setEmployeeId(rs.getInt("employee_id"));
                a.setEmployeeName(rs.getString("employee_name"));
                a.setAttendanceDate(
                        rs.getDate("attendance_date").toLocalDate());

                if (rs.getTime("time_in") != null) {
                    a.setTimeIn(
                            rs.getTime("time_in").toLocalTime());
                }

                if (rs.getTime("time_out") != null) {
                    a.setTimeOut(
                            rs.getTime("time_out").toLocalTime());
                }

                a.setRegularHours(rs.getDouble("regular_hours"));
                a.setOvertimeHours(rs.getDouble("overtime_hours"));
                a.setStatus(rs.getString("status"));

                list.add(a);
            }

        } catch (SQLException e) {
            System.out.println("Get Attendance Error: "
                    + e.getMessage());
        }

        return list;
    }

    // 3. UPDATE ATTENDANCE
    public boolean updateAttendance(Attendance attendance) {

        String sql = "UPDATE attendance SET "
                + "employee_id = ?, attendance_date = ?, "
                + "time_in = ?, time_out = ?, "
                + "regular_hours = ?, overtime_hours = ?, status = ? "
                + "WHERE attendance_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, attendance.getEmployeeId());

            pst.setDate(2, Date.valueOf(
                    attendance.getAttendanceDate()));

            pst.setTime(3, Time.valueOf(attendance.getTimeIn()));
            pst.setTime(4, Time.valueOf(attendance.getTimeOut()));

            pst.setDouble(5, attendance.getRegularHours());
            pst.setDouble(6, attendance.getOvertimeHours());
            pst.setString(7, attendance.getStatus());

            pst.setInt(8, attendance.getAttendanceId());

            return pst.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Update Attendance Error: "
                    + e.getMessage());
            return false;
        }
    }

    // 4. DELETE ATTENDANCE
    public boolean deleteAttendance(int attendanceId) {

        String sql = "DELETE FROM attendance "
                + "WHERE attendance_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, attendanceId);

            return pst.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Delete Attendance Error: "
                    + e.getMessage());
            return false;
        }
    }

    // 5. SEARCH ATTENDANCE
    public List<Attendance> searchAttendance(String keyword) {

        List<Attendance> list = new ArrayList<>();

        String sql = "SELECT a.*, "
                + "CONCAT(e.first_name, ' ', e.last_name) AS employee_name "
                + "FROM attendance a "
                + "JOIN employees e ON a.employee_id = e.employee_id "
                + "WHERE e.first_name LIKE ? "
                + "OR e.last_name LIKE ? "
                + "OR a.status LIKE ? "
                + "OR CAST(a.employee_id AS CHAR) LIKE ? "
                + "ORDER BY a.attendance_date DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            String search = "%" + keyword + "%";

            pst.setString(1, search);
            pst.setString(2, search);
            pst.setString(3, search);
            pst.setString(4, search);

            try (ResultSet rs = pst.executeQuery()) {

                while (rs.next()) {

                    Attendance a = new Attendance();

                    a.setAttendanceId(rs.getInt("attendance_id"));
                    a.setEmployeeId(rs.getInt("employee_id"));
                    a.setEmployeeName(rs.getString("employee_name"));

                    a.setAttendanceDate(
                            rs.getDate("attendance_date").toLocalDate());

                    if (rs.getTime("time_in") != null) {
                        a.setTimeIn(
                                rs.getTime("time_in").toLocalTime());
                    }

                    if (rs.getTime("time_out") != null) {
                        a.setTimeOut(
                                rs.getTime("time_out").toLocalTime());
                    }

                    a.setRegularHours(rs.getDouble("regular_hours"));
                    a.setOvertimeHours(rs.getDouble("overtime_hours"));
                    a.setStatus(rs.getString("status"));

                    list.add(a);
                }
            }

        } catch (SQLException e) {
            System.out.println("Search Attendance Error: "
                    + e.getMessage());
        }

        return list;
    }
}
