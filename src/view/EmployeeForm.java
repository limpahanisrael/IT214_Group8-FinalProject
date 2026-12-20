
package view;

import dao.EmployeeDAO;
import model.Employee;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class EmployeeForm extends JFrame {

    private JTextField txtEmployeeId;
    private JTextField txtFirstName;
    private JTextField txtLastName;
    private JComboBox<String> cmbGender;
    private JTextField txtContact;
    private JTextField txtAddress;
    private JTextField txtPosition;
    private JTextField txtDateHired;
    private JComboBox<String> cmbStatus;
    private JTextField txtSearch;

    private JTable employeeTable;
    private DefaultTableModel tableModel;

    private EmployeeDAO employeeDAO;

    public EmployeeForm() {

        employeeDAO = new EmployeeDAO();

        setTitle("Employee Payroll Management System - Employees");
        setSize(1100, 800);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // TITLE
        JLabel lblTitle = new JLabel(
                "EMPLOYEE MANAGEMENT", SwingConstants.CENTER);

        lblTitle.setFont(new Font("Arial", Font.BOLD, 25));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setOpaque(true);
        lblTitle.setBackground(new Color(35, 55, 90));
        lblTitle.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));

        add(lblTitle, BorderLayout.NORTH);

        // MAIN PANEL
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 15, 15));

        // FORM PANEL
        JPanel formPanel = new JPanel(new GridLayout(5, 4, 10, 12));
        formPanel.setBorder(BorderFactory.createTitledBorder(
                "Employee Information"));

        txtEmployeeId = new JTextField();
        txtEmployeeId.setEditable(false);

        txtFirstName = new JTextField();
        txtLastName = new JTextField();

        cmbGender = new JComboBox<>(
                new String[]{"Male", "Female", "Other"});

        txtContact = new JTextField();
        txtAddress = new JTextField();
        txtPosition = new JTextField();

        txtDateHired = new JTextField();
        txtDateHired.setToolTipText("Format: YYYY-MM-DD");

        cmbStatus = new JComboBox<>(
                new String[]{"Active", "Inactive"});

        addField(formPanel, "Employee ID:", txtEmployeeId);
        addField(formPanel, "First Name:", txtFirstName);

        addField(formPanel, "Last Name:", txtLastName);
        addField(formPanel, "Gender:", cmbGender);

        addField(formPanel, "Contact Number:", txtContact);
        addField(formPanel, "Address:", txtAddress);

        addField(formPanel, "Position:", txtPosition);
        addField(formPanel, "Date Hired:", txtDateHired);

        addField(formPanel, "Status:", cmbStatus);

        mainPanel.add(formPanel, BorderLayout.NORTH);

        // BUTTON PANEL
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        JButton btnAdd = new JButton("Add Employee");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        JButton btnClear = new JButton("Clear");

        btnAdd.setBackground(new Color(40, 167, 69));
        btnUpdate.setBackground(new Color(0, 123, 255));
        btnDelete.setBackground(new Color(220, 53, 69));

        btnAdd.setForeground(Color.WHITE);
        btnUpdate.setForeground(Color.WHITE);
        btnDelete.setForeground(Color.WHITE);

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnClear);

        // SEARCH PANEL
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        txtSearch = new JTextField(25);
        JButton btnSearch = new JButton("Search");
        JButton btnRefresh = new JButton("Refresh");

        searchPanel.add(new JLabel("Search Employee:"));
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);
        searchPanel.add(btnRefresh);

        JPanel topPanel = new JPanel(new BorderLayout());

        topPanel.add(buttonPanel, BorderLayout.NORTH);
        topPanel.add(searchPanel, BorderLayout.SOUTH);

        mainPanel.add(topPanel, BorderLayout.CENTER);

        // EMPLOYEE TABLE
        String[] columns = {
                "Employee ID",
                "First Name",
                "Last Name",
                "Gender",
                "Contact",
                "Address",
                "Position",
                "Date Hired",
                "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        employeeTable = new JTable(tableModel);
        employeeTable.setRowHeight(25);
        employeeTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(employeeTable);
        scrollPane.setPreferredSize(new Dimension(1000, 190));

        JPanel tablePanel = new JPanel(new BorderLayout());

        tablePanel.setBorder(BorderFactory.createTitledBorder(
                "Employee Records"));

        tablePanel.add(scrollPane, BorderLayout.CENTER);

        add(mainPanel, BorderLayout.CENTER);
        add(tablePanel, BorderLayout.SOUTH);

        // BUTTON ACTIONS

        btnAdd.addActionListener(e -> addEmployee());

        btnUpdate.addActionListener(e -> updateEmployee());

        btnDelete.addActionListener(e -> deleteEmployee());

        btnClear.addActionListener(e -> clearFields());

        btnSearch.addActionListener(e -> searchEmployee());

        btnRefresh.addActionListener(e -> loadEmployees());

        // TABLE SELECTION
        employeeTable.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()) {

                int row = employeeTable.getSelectedRow();

                if (row >= 0) {
                    displaySelectedEmployee(row);
                }
            }
        });

        // LOAD RECORDS
        loadEmployees();

        setVisible(true);
    }

    // ADD FORM FIELD
    private void addField(JPanel panel, String label, JComponent field) {

        panel.add(new JLabel(label));
        panel.add(field);
    }

    // ADD EMPLOYEE
    private void addEmployee() {

        if (!validateFields()) {
            return;
        }

        try {

            Employee employee = new Employee();

            employee.setFirstName(txtFirstName.getText().trim());
            employee.setLastName(txtLastName.getText().trim());
            employee.setGender(cmbGender.getSelectedItem().toString());
            employee.setContactNumber(txtContact.getText().trim());
            employee.setAddress(txtAddress.getText().trim());
            employee.setPosition(txtPosition.getText().trim());

            employee.setDateHired(
                    LocalDate.parse(txtDateHired.getText().trim()));

            employee.setStatus(cmbStatus.getSelectedItem().toString());

            if (employeeDAO.addEmployee(employee)) {

                JOptionPane.showMessageDialog(this,
                        "Employee added successfully!");

                clearFields();
                loadEmployees();

            } else {

                JOptionPane.showMessageDialog(this,
                        "Failed to add employee.");
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(this,
                    "Invalid date! Use YYYY-MM-DD.");
        }
    }

    // DISPLAY ALL EMPLOYEES
    private void loadEmployees() {

        tableModel.setRowCount(0);

        List<Employee> employees = employeeDAO.getAllEmployees();

        for (Employee employee : employees) {

            tableModel.addRow(new Object[]{

                    employee.getEmployeeId(),
                    employee.getFirstName(),
                    employee.getLastName(),
                    employee.getGender(),
                    employee.getContactNumber(),
                    employee.getAddress(),
                    employee.getPosition(),
                    employee.getDateHired(),
                    employee.getStatus()

            });
        }
    }

    // DISPLAY SELECTED EMPLOYEE
    private void displaySelectedEmployee(int row) {

        txtEmployeeId.setText(
                tableModel.getValueAt(row, 0).toString());

        txtFirstName.setText(
                tableModel.getValueAt(row, 1).toString());

        txtLastName.setText(
                tableModel.getValueAt(row, 2).toString());

        cmbGender.setSelectedItem(
                tableModel.getValueAt(row, 3).toString());

        txtContact.setText(
                tableModel.getValueAt(row, 4).toString());

        txtAddress.setText(
                tableModel.getValueAt(row, 5).toString());

        txtPosition.setText(
                tableModel.getValueAt(row, 6).toString());

        txtDateHired.setText(
                tableModel.getValueAt(row, 7).toString());

        cmbStatus.setSelectedItem(
                tableModel.getValueAt(row, 8).toString());
    }

    // UPDATE EMPLOYEE
    private void updateEmployee() {

        if (txtEmployeeId.getText().isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "Please select an employee first.");

            return;
        }

        if (!validateFields()) {
            return;
        }

        try {

            Employee employee = new Employee();

            employee.setEmployeeId(
                    Integer.parseInt(txtEmployeeId.getText()));

            employee.setFirstName(txtFirstName.getText().trim());
            employee.setLastName(txtLastName.getText().trim());
            employee.setGender(cmbGender.getSelectedItem().toString());
            employee.setContactNumber(txtContact.getText().trim());
            employee.setAddress(txtAddress.getText().trim());
            employee.setPosition(txtPosition.getText().trim());

            employee.setDateHired(
                    LocalDate.parse(txtDateHired.getText().trim()));

            employee.setStatus(cmbStatus.getSelectedItem().toString());

            if (employeeDAO.updateEmployee(employee)) {

                JOptionPane.showMessageDialog(this,
                        "Employee updated successfully!");

                clearFields();
                loadEmployees();

            } else {

                JOptionPane.showMessageDialog(this,
                        "Failed to update employee.");
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(this,
                    "Invalid date or employee information.");
        }
    }

    // DELETE EMPLOYEE
    private void deleteEmployee() {

        if (txtEmployeeId.getText().isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "Please select an employee first.");

            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this employee?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {

            int employeeId = Integer.parseInt(
                    txtEmployeeId.getText());

            if (employeeDAO.deleteEmployee(employeeId)) {

                JOptionPane.showMessageDialog(this,
                        "Employee deleted successfully!");

                clearFields();
                loadEmployees();

            } else {

                JOptionPane.showMessageDialog(this,
                        "Failed to delete employee. "
                        + "Check whether related attendance or payroll records exist.");
            }
        }
    }

    // SEARCH EMPLOYEE
    private void searchEmployee() {

        String keyword = txtSearch.getText().trim();

        tableModel.setRowCount(0);

        List<Employee> employees =
                employeeDAO.searchEmployee(keyword);

        for (Employee employee : employees) {

            tableModel.addRow(new Object[]{

                    employee.getEmployeeId(),
                    employee.getFirstName(),
                    employee.getLastName(),
                    employee.getGender(),
                    employee.getContactNumber(),
                    employee.getAddress(),
                    employee.getPosition(),
                    employee.getDateHired(),
                    employee.getStatus()

            });
        }

        if (employees.isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "No employee records found.");
        }
    }

    // VALIDATE INPUT FIELDS
    private boolean validateFields() {

        if (txtFirstName.getText().trim().isEmpty()
                || txtLastName.getText().trim().isEmpty()
                || txtContact.getText().trim().isEmpty()
                || txtAddress.getText().trim().isEmpty()
                || txtPosition.getText().trim().isEmpty()
                || txtDateHired.getText().trim().isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "Please complete all required fields.");

            return false;
        }

        try {

            LocalDate.parse(txtDateHired.getText().trim());

        } catch (Exception e) {

            JOptionPane.showMessageDialog(this,
                    "Invalid date! Use YYYY-MM-DD.");

            return false;
        }

        if (LocalDate.parse(txtDateHired.getText().trim())
                .isAfter(LocalDate.now())) {

            JOptionPane.showMessageDialog(this,
                    "Date hired cannot be in the future.");

            return false;
        }

        return true;
    }

    // CLEAR FIELDS
    private void clearFields() {

        txtEmployeeId.setText("");
        txtFirstName.setText("");
        txtLastName.setText("");
        cmbGender.setSelectedIndex(0);
        txtContact.setText("");
        txtAddress.setText("");
        txtPosition.setText("");
        txtDateHired.setText("");
        cmbStatus.setSelectedIndex(0);

        employeeTable.clearSelection();
    }

    // MAIN METHOD FOR TESTING
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            new EmployeeForm();

        });
    }
}
