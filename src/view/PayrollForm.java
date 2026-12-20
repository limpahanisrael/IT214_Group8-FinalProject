
package view;

import dao.EmployeeDAO;
import dao.PayrollDAO;
import model.Employee;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PayrollForm extends JFrame {

    private JComboBox<String> employeeCombo;
    private JTextField startDateField;
    private JTextField endDateField;
    private JTextField deductionsField;

    private final EmployeeDAO employeeDAO = new EmployeeDAO();
    private final PayrollDAO payrollDAO = new PayrollDAO();

    private final Map<String, Integer> employeeMap = new HashMap<>();

    public PayrollForm() {

        setTitle("Payroll Generation");
        setSize(550, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        createForm();
        loadEmployees();
    }

    private void createForm() {

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(20, 25, 20, 25)
        );

        JLabel title = new JLabel("GENERATE PAYROLL");
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setHorizontalAlignment(SwingConstants.CENTER);

        mainPanel.add(title, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridLayout(4, 2, 10, 15));

        employeeCombo = new JComboBox<>();

        startDateField = new JTextField(
                LocalDate.now().withDayOfMonth(1).toString()
        );

        endDateField = new JTextField(
                LocalDate.now().toString()
        );

        deductionsField = new JTextField("0.00");

        formPanel.add(new JLabel("Select Employee:"));
        formPanel.add(employeeCombo);

        formPanel.add(new JLabel("Period Start (YYYY-MM-DD):"));
        formPanel.add(startDateField);

        formPanel.add(new JLabel("Period End (YYYY-MM-DD):"));
        formPanel.add(endDateField);

        formPanel.add(new JLabel("Deductions:"));
        formPanel.add(deductionsField);

        JButton generateButton = new JButton("Generate Payroll");
        JButton clearButton = new JButton("Clear");
        JButton reportsButton = new JButton("View Payroll Reports");

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(generateButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(reportsButton);

        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        generateButton.addActionListener(e -> generatePayroll());
        clearButton.addActionListener(e -> clearForm());

        reportsButton.addActionListener(e -> {
            new PayrollReportForm().setVisible(true);
        });
    }

    // LOAD ACTIVE EMPLOYEES
    private void loadEmployees() {

        employeeCombo.removeAllItems();
        employeeMap.clear();

        List<Employee> employees = employeeDAO.getAllEmployees();

        for (Employee employee : employees) {

            if ("Active".equalsIgnoreCase(employee.getStatus())) {

                String item = employee.getEmployeeId()
                        + " - " + employee.getFullName();

                employeeCombo.addItem(item);
                employeeMap.put(item, employee.getEmployeeId());
            }
        }
    }

    // GENERATE PAYROLL
    private void generatePayroll() {

        try {

            String selected =
                    (String) employeeCombo.getSelectedItem();

            if (selected == null) {
                throw new IllegalArgumentException(
                        "Please select an employee."
                );
            }

            Integer employeeId = employeeMap.get(selected);

            if (employeeId == null) {
                throw new IllegalArgumentException(
                        "Invalid employee selection."
                );
            }

            LocalDate startDate =
                    LocalDate.parse(startDateField.getText().trim());

            LocalDate endDate =
                    LocalDate.parse(endDateField.getText().trim());

            BigDecimal deductions =
                    new BigDecimal(deductionsField.getText().trim());

            if (startDate.isAfter(endDate)) {
                throw new IllegalArgumentException(
                        "Start date cannot be after end date."
                );
            }

            if (endDate.isAfter(LocalDate.now())) {
                throw new IllegalArgumentException(
                        "Payroll end date cannot be in the future."
                );
            }

            if (deductions.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException(
                        "Deductions cannot be negative."
                );
            }

            boolean success = payrollDAO.generatePayroll(
                    employeeId,
                    startDate,
                    endDate,
                    deductions
            );

            if (success) {

                JOptionPane.showMessageDialog(
                        this,
                        "Payroll generated successfully!"
                );

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Payroll was not generated. Check attendance, "
                        + "salary rate, or whether this payroll period "
                        + "already exists."
                );
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please check your inputs: " + e.getMessage()
            );
        }
    }

    // CLEAR FORM
    private void clearForm() {

        startDateField.setText(
                LocalDate.now().withDayOfMonth(1).toString()
        );

        endDateField.setText(LocalDate.now().toString());
        deductionsField.setText("0.00");

        if (employeeCombo.getItemCount() > 0) {
            employeeCombo.setSelectedIndex(0);
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new PayrollForm().setVisible(true);
        });
    }
}
