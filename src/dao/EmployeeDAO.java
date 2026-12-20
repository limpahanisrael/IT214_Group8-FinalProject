
package dao;

import database.DBConnection;
import model.Employee;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class EmployeeDAO {

    // 1. ADD EMPLOYEE
    public boolean addEmployee(Employee employee) {

        String sql = "INSERT INTO employees "
                + "(first_name, last_name, gender, contact_number, "
                + "address, position, date_hired, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, employee.getFirstName());
            pst.setString(2, employee.getLastName());
            pst.setString(3, employee.getGender());
            pst.setString(4, employee.getContactNumber());
            pst.setString(5, employee.getAddress());
            pst.setString(6, employee.getPosition());
            pst.setDate(7, java.sql.Date.valueOf(
                    employee.getDateHired()));
            pst.setString(8, employee.getStatus());

            return pst.executeUpdate() > 0;

        } catch (SQLException | NullPointerException e) {
            System.out.println("Add Employee Error: " + e.getMessage());
            return false;
        }
    }

    // 2. GET ALL EMPLOYEES
    public List<Employee> getAllEmployees() {

        List<Employee> employees = new ArrayList<>();

        String sql = "SELECT * FROM employees ORDER BY employee_id DESC";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {

                Employee employee = new Employee();

                employee.setEmployeeId(rs.getInt("employee_id"));
                employee.setFirstName(rs.getString("first_name"));
                employee.setLastName(rs.getString("last_name"));
                employee.setGender(rs.getString("gender"));
                employee.setContactNumber(rs.getString("contact_number"));
                employee.setAddress(rs.getString("address"));
                employee.setPosition(rs.getString("position"));

                java.sql.Date date = rs.getDate("date_hired");

                if (date != null) {
                    employee.setDateHired(date.toLocalDate());
                }

                employee.setStatus(rs.getString("status"));

                employees.add(employee);
            }

        } catch (SQLException | NullPointerException e) {
            System.out.println("Get Employees Error: " + e.getMessage());
        }

        return employees;
    }

    // 3. UPDATE EMPLOYEE
    public boolean updateEmployee(Employee employee) {

        String sql = "UPDATE employees SET "
                + "first_name = ?, last_name = ?, gender = ?, "
                + "contact_number = ?, address = ?, position = ?, "
                + "date_hired = ?, status = ? "
                + "WHERE employee_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, employee.getFirstName());
            pst.setString(2, employee.getLastName());
            pst.setString(3, employee.getGender());
            pst.setString(4, employee.getContactNumber());
            pst.setString(5, employee.getAddress());
            pst.setString(6, employee.getPosition());
            pst.setDate(7, java.sql.Date.valueOf(
                    employee.getDateHired()));
            pst.setString(8, employee.getStatus());
            pst.setInt(9, employee.getEmployeeId());

            return pst.executeUpdate() > 0;

        } catch (SQLException | NullPointerException e) {
            System.out.println("Update Employee Error: " + e.getMessage());
            return false;
        }
    }

    // 4. DELETE EMPLOYEE
    public boolean deleteEmployee(int employeeId) {

        String sql = "DELETE FROM employees WHERE employee_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, employeeId);

            return pst.executeUpdate() > 0;

        } catch (SQLException | NullPointerException e) {
            System.out.println("Delete Employee Error: " + e.getMessage());
            return false;
        }
    }

    // 5. SEARCH EMPLOYEE
    public List<Employee> searchEmployee(String keyword) {

        List<Employee> employees = new ArrayList<>();

        String sql = "SELECT * FROM employees "
                + "WHERE first_name LIKE ? "
                + "OR last_name LIKE ? "
                + "OR position LIKE ? "
                + "OR CAST(employee_id AS CHAR) LIKE ? "
                + "ORDER BY employee_id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            String search = "%" + keyword + "%";

            pst.setString(1, search);
            pst.setString(2, search);
            pst.setString(3, search);
            pst.setString(4, search);

            try (ResultSet rs = pst.executeQuery()) {

                while (rs.next()) {

                    Employee employee = new Employee();

                    employee.setEmployeeId(rs.getInt("employee_id"));
                    employee.setFirstName(rs.getString("first_name"));
                    employee.setLastName(rs.getString("last_name"));
                    employee.setGender(rs.getString("gender"));
                    employee.setContactNumber(rs.getString("contact_number"));
                    employee.setAddress(rs.getString("address"));
                    employee.setPosition(rs.getString("position"));

                    java.sql.Date date = rs.getDate("date_hired");

                    if (date != null) {
                        employee.setDateHired(date.toLocalDate());
                    }

                    employee.setStatus(rs.getString("status"));

                    employees.add(employee);
                }
            }

        } catch (SQLException | NullPointerException e) {
            System.out.println("Search Employee Error: " + e.getMessage());
        }

        return employees;
    }
}
