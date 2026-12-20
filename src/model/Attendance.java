
package model;

import java.time.LocalDate;
import java.time.LocalTime;

public class Attendance {

    // Attributes (Encapsulation)
    private int attendanceId;
    private int employeeId;
    private String employeeName;
    private LocalDate attendanceDate;
    private LocalTime timeIn;
    private LocalTime timeOut;
    private double regularHours;
    private double overtimeHours;
    private String status;

    // Default Constructor
    public Attendance() {
    }

    // Parameterized Constructor
    public Attendance(int attendanceId, int employeeId,
            String employeeName, LocalDate attendanceDate,
            LocalTime timeIn, LocalTime timeOut,
            double regularHours, double overtimeHours,
            String status) {

        this.attendanceId = attendanceId;
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.attendanceDate = attendanceDate;
        this.timeIn = timeIn;
        this.timeOut = timeOut;
        this.regularHours = regularHours;
        this.overtimeHours = overtimeHours;
        this.status = status;
    }

    // Getters and Setters

    public int getAttendanceId() {
        return attendanceId;
    }

    public void setAttendanceId(int attendanceId) {
        this.attendanceId = attendanceId;
    }

    public int getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(int employeeId) {
        this.employeeId = employeeId;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;
    }

    public LocalDate getAttendanceDate() {
        return attendanceDate;
    }

    public void setAttendanceDate(LocalDate attendanceDate) {
        this.attendanceDate = attendanceDate;
    }

    public LocalTime getTimeIn() {
        return timeIn;
    }

    public void setTimeIn(LocalTime timeIn) {
        this.timeIn = timeIn;
    }

    public LocalTime getTimeOut() {
        return timeOut;
    }

    public void setTimeOut(LocalTime timeOut) {
        this.timeOut = timeOut;
    }

    public double getRegularHours() {
        return regularHours;
    }

    public void setRegularHours(double regularHours) {
        this.regularHours = regularHours;
    }

    public double getOvertimeHours() {
        return overtimeHours;
    }

    public void setOvertimeHours(double overtimeHours) {
        this.overtimeHours = overtimeHours;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    // Calculate working hours
    public void calculateHours() {

        if (timeIn == null || timeOut == null) {
            regularHours = 0;
            overtimeHours = 0;
            return;
        }

        long minutes = java.time.Duration.between(
                timeIn, timeOut).toMinutes();

        if (minutes < 0) {
            throw new IllegalArgumentException(
                    "Time out must be after time in.");
        }

        // Assumption: one-hour unpaid break
        double totalHours = Math.max(0, minutes / 60.0 - 1);

        regularHours = Math.min(totalHours, 8);
        overtimeHours = Math.max(0, totalHours - 8);
    }

    @Override
    public String toString() {
        return "Attendance ID: " + attendanceId
                + "\nEmployee ID: " + employeeId
                + "\nEmployee Name: " + employeeName
                + "\nDate: " + attendanceDate
                + "\nTime In: " + timeIn
                + "\nTime Out: " + timeOut
                + "\nRegular Hours: " + regularHours
                + "\nOvertime Hours: " + overtimeHours
                + "\nStatus: " + status;
    }
}
