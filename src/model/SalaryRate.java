
package model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class SalaryRate {

    private int rateId;
    private int employeeId;
    private String employeeName;
    private BigDecimal hourlyRate;
    private BigDecimal overtimeMultiplier;
    private LocalDate effectiveDate;
    private String status;

    public SalaryRate() {
    }

    public SalaryRate(int rateId, int employeeId,
            String employeeName, BigDecimal hourlyRate,
            BigDecimal overtimeMultiplier,
            LocalDate effectiveDate, String status) {

        this.rateId = rateId;
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.hourlyRate = hourlyRate;
        this.overtimeMultiplier = overtimeMultiplier;
        this.effectiveDate = effectiveDate;
        this.status = status;
    }

    public int getRateId() {
        return rateId;
    }

    public void setRateId(int rateId) {
        this.rateId = rateId;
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

    public BigDecimal getHourlyRate() {
        return hourlyRate;
    }

    public void setHourlyRate(BigDecimal hourlyRate) {
        this.hourlyRate = hourlyRate;
    }

    public BigDecimal getOvertimeMultiplier() {
        return overtimeMultiplier;
    }

    public void setOvertimeMultiplier(BigDecimal overtimeMultiplier) {
        this.overtimeMultiplier = overtimeMultiplier;
    }

    public LocalDate getEffectiveDate() {
        return effectiveDate;
    }

    public void setEffectiveDate(LocalDate effectiveDate) {
        this.effectiveDate = effectiveDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
