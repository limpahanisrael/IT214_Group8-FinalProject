
package view;

import dao.EmployeeDAO;
import dao.SalaryRateDAO;
import model.Employee;
import model.SalaryRate;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SalaryRateForm extends JFrame {

    private JComboBox<String> employeeCombo;
    private JTextField rateIdField;
    private JTextField hourlyRateField;
    private JTextField overtimeField;
    private JTextField effectiveDateField;
    private JComboBox<String> statusCombo;
    private JTextField searchField;

    private JTable salaryTable;
    private DefaultTableModel tableModel;

    private final SalaryRateDAO salaryRateDAO = new SalaryRateDAO();
    private final EmployeeDAO employeeDAO = new EmployeeDAO();

    private final Map<String, Integer> employeeMap = new HashMap<>();

    public SalaryRateForm() {

        setTitle("Employee Salary Rate Management");
        setSize(950, 650);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        createForm();
        loadEmployees();
        loadSalaryRates();
    }

    private void createForm() {

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel title = new JLabel("SALARY RATE MANAGEMENT");
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setHorizontalAlignment(SwingConstants.CENTER);

        mainPanel.add(title, BorderLayout.NORTH);

        // FORM PANEL
        JPanel formPanel = new JPanel(new GridLayout(6, 2, 10, 10));

        rateIdField = new JTextField();
        rateIdField.setEditable(false);

        employeeCombo = new JComboBox<>();
        hourlyRateField = new JTextField();
        overtimeField = new JTextField("1.25");
        effectiveDateField = new JTextField(LocalDate.now().toString());

        statusCombo = new JComboBox<>(
                new String[]{"Active", "Inactive"}
        );

        formPanel.add(new JLabel("Rate ID:"));
        formPanel.add(rateIdField);

        formPanel.add(new JLabel("Employee:"));
        formPanel.add(employeeCombo);

        formPanel.add(new JLabel("Hourly Rate:"));
        formPanel.add(hourlyRateField);

        formPanel.add(new JLabel("Overtime Multiplier:"));
        formPanel.add(overtimeField);

        formPanel.add(new JLabel("Effective Date (YYYY-MM-DD):"));
        formPanel.add(effectiveDateField);

        formPanel.add(new JLabel("Status:"));
        formPanel.add(statusCombo);

        // BUTTON PANEL
        JPanel buttonPanel = new JPanel(new FlowLayout());

        JButton addButton = new JButton("Add");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");
        JButton clearButton = new JButton("Clear");
        JButton refreshButton = new JButton("Refresh");
        JButton searchButton = new JButton("Search");

        searchField = new JTextField(12);

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(refreshButton);
        buttonPanel.add(searchField);
        buttonPanel.add(searchButton);

        // TABLE
        tableModel = new DefaultTableModel(
                new String[]{
                    "Rate ID",
                    "Employee ID",
                    "Employee Name",
                    "Hourly Rate",
                    "OT Multiplier",
                    "Effective Date",
                    "Status"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        salaryTable = new JTable(tableModel);
        salaryTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        JScrollPane scrollPane = new JScrollPane(salaryTable);

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.add(formPanel, BorderLayout.NORTH);
        centerPanel.add(buttonPanel, BorderLayout.CENTER);

        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(scrollPane, BorderLayout.SOUTH);

        // Give the table enough space
        scrollPane.setPreferredSize(new Dimension(900, 250));

        add(mainPanel);

        // BUTTON ACTIONS
        addButton.addActionListener(e -> addSalaryRate());
        updateButton.addActionListener(e -> updateSalaryRate());
        deleteButton.addActionListener(e -> deleteSalaryRate());
        clearButton.addActionListener(e -> clearForm());
        refreshButton.addActionListener(e -> loadSalaryRates());
        searchButton.addActionListener(e -> searchSalaryRate());

        salaryTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                displaySelectedRate();
            }
        });
    }

    // LOAD ACTIVE EMPLOYEES INTO COMBOBOX
    private void loadEmployees() {

        employeeCombo.removeAllItems();
        employeeMap.clear();

        List<Employee> employees = employeeDAO.getAllEmployees();

        for (Employee employee : employees) {

            if ("Active".equalsIgnoreCase(employee.getStatus())) {

                String item = employee.getEmployeeId()
                        + " - " + employee.getFullName();

                employeeCombo.addItem(item);

                employeeMap.put(
                        item,
                        employee.getEmployeeId()
                );
            }
        }
    }

    // GET SELECTED EMPLOYEE ID
    private int getSelectedEmployeeId() {

        String selected = (String) employeeCombo.getSelectedItem();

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

        return employeeId;
    }

    // VALIDATE FORM AND CREATE OBJECT
    private SalaryRate getRateFromForm() {

        int employeeId = getSelectedEmployeeId();

        BigDecimal hourlyRate =
                new BigDecimal(hourlyRateField.getText().trim());

        BigDecimal overtimeMultiplier =
                new BigDecimal(overtimeField.getText().trim());

        LocalDate effectiveDate =
                LocalDate.parse(effectiveDateField.getText().trim());

        if (hourlyRate.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Hourly rate must be greater than zero."
            );
        }

        if (overtimeMultiplier.compareTo(BigDecimal.ONE) < 0) {
            throw new IllegalArgumentException(
                    "Overtime multiplier must be at least 1.00."
            );
        }

        if (effectiveDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Effective date cannot be in the future."
            );
        }

        SalaryRate rate = new SalaryRate();

        rate.setEmployeeId(employeeId);
        rate.setHourlyRate(hourlyRate);
        rate.setOvertimeMultiplier(overtimeMultiplier);
        rate.setEffectiveDate(effectiveDate);
        rate.setStatus(statusCombo.getSelectedItem().toString());

        return rate;
    }

    // ADD SALARY RATE
    private void addSalaryRate() {

        try {
            SalaryRate rate = getRateFromForm();

            if (salaryRateDAO.addSalaryRate(rate)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Salary rate added successfully!"
                );

                loadSalaryRates();
                clearForm();

            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Unable to add salary rate."
                );
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please check your inputs: " + e.getMessage()
            );
        }
    }

    // UPDATE SALARY RATE
    private void updateSalaryRate() {

        try {
            if (rateIdField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(
                        this,
                        "Please select a salary rate from the table."
                );
                return;
            }

            SalaryRate rate = getRateFromForm();

            rate.setRateId(
                    Integer.parseInt(rateIdField.getText())
            );

            if (salaryRateDAO.updateSalaryRate(rate)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Salary rate updated successfully!"
                );

                loadSalaryRates();
                clearForm();

            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Unable to update salary rate."
                );
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please check your inputs: " + e.getMessage()
            );
        }
    }

    // DELETE SALARY RATE
    private void deleteSalaryRate() {

        if (rateIdField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a salary rate first."
            );
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this salary rate?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {

            int rateId = Integer.parseInt(rateIdField.getText());

            if (salaryRateDAO.deleteSalaryRate(rateId)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Salary rate deleted successfully!"
                );

                loadSalaryRates();
                clearForm();

            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Unable to delete salary rate."
                );
            }
        }
    }

    // DISPLAY ALL SALARY RATES
    private void loadSalaryRates() {

        tableModel.setRowCount(0);

        List<SalaryRate> rates =
                salaryRateDAO.getAllSalaryRates();

        for (SalaryRate rate : rates) {

            tableModel.addRow(new Object[]{
                rate.getRateId(),
                rate.getEmployeeId(),
                rate.getEmployeeName(),
                rate.getHourlyRate(),
                rate.getOvertimeMultiplier(),
                rate.getEffectiveDate(),
                rate.getStatus()
            });
        }
    }

    // SEARCH SALARY RATE
    private void searchSalaryRate() {

        String keyword = searchField.getText().trim();

        tableModel.setRowCount(0);

        List<SalaryRate> rates =
                salaryRateDAO.searchSalaryRate(keyword);

        for (SalaryRate rate : rates) {

            tableModel.addRow(new Object[]{
                rate.getRateId(),
                rate.getEmployeeId(),
                rate.getEmployeeName(),
                rate.getHourlyRate(),
                rate.getOvertimeMultiplier(),
                rate.getEffectiveDate(),
                rate.getStatus()
            });
        }
    }

    // DISPLAY SELECTED TABLE ROW
    private void displaySelectedRate() {

        int row = salaryTable.getSelectedRow();

        if (row >= 0) {

            rateIdField.setText(
                    tableModel.getValueAt(row, 0).toString()
            );

            int employeeId = Integer.parseInt(
                    tableModel.getValueAt(row, 1).toString()
            );

            for (int i = 0; i < employeeCombo.getItemCount(); i++) {

                String item = employeeCombo.getItemAt(i);

                if (employeeMap.get(item) == employeeId) {
                    employeeCombo.setSelectedItem(item);
                    break;
                }
            }

            hourlyRateField.setText(
                    tableModel.getValueAt(row, 3).toString()
            );

            overtimeField.setText(
                    tableModel.getValueAt(row, 4).toString()
            );

            effectiveDateField.setText(
                    tableModel.getValueAt(row, 5).toString()
            );

            statusCombo.setSelectedItem(
                    tableModel.getValueAt(row, 6).toString()
            );
        }
    }

    // CLEAR FORM
    private void clearForm() {

        rateIdField.setText("");
        hourlyRateField.setText("");
        overtimeField.setText("1.25");
        effectiveDateField.setText(LocalDate.now().toString());
        statusCombo.setSelectedItem("Active");

        salaryTable.clearSelection();
    }

    // MAIN METHOD FOR TESTING
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new SalaryRateForm().setVisible(true);
        });
    }
}
  