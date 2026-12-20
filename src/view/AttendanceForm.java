
package view;

import dao.AttendanceDAO;
import dao.EmployeeDAO;
import model.Attendance;
import model.Employee;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AttendanceForm extends JFrame {

    private JComboBox<String> cmbEmployee;
    private JComboBox<String> cmbStatus;

    private JTextField txtAttendanceId;
    private JTextField txtDate;
    private JTextField txtTimeIn;
    private JTextField txtTimeOut;
    private JTextField txtSearch;

    private JLabel lblRegularHours;
    private JLabel lblOvertimeHours;

    private JTable attendanceTable;
    private DefaultTableModel tableModel;

    private AttendanceDAO attendanceDAO;
    private EmployeeDAO employeeDAO;

    private Map<String, Integer> employeeMap;

    public AttendanceForm() {

        attendanceDAO = new AttendanceDAO();
        employeeDAO = new EmployeeDAO();

        employeeMap = new HashMap<>();

        setTitle("Employee Payroll System - Attendance");
        setSize(1150, 820);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // TITLE
        JLabel lblTitle = new JLabel(
                "ATTENDANCE MANAGEMENT",
                SwingConstants.CENTER
        );

        lblTitle.setFont(new Font("Arial", Font.BOLD, 25));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setOpaque(true);
        lblTitle.setBackground(new Color(35, 55, 90));

        lblTitle.setBorder(
                BorderFactory.createEmptyBorder(20, 10, 20, 10));

        add(lblTitle, BorderLayout.NORTH);

        // MAIN PANEL
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));

        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(10, 15, 10, 15));

        // FORM PANEL
        JPanel formPanel = new JPanel(
                new GridLayout(5, 4, 10, 12));

        formPanel.setBorder(
                BorderFactory.createTitledBorder(
                        "Attendance Information"));

        txtAttendanceId = new JTextField();
        txtAttendanceId.setEditable(false);

        cmbEmployee = new JComboBox<>();

        txtDate = new JTextField();
        txtDate.setToolTipText("YYYY-MM-DD");

        txtTimeIn = new JTextField();
        txtTimeIn.setToolTipText("HH:mm");

        txtTimeOut = new JTextField();
        txtTimeOut.setToolTipText("HH:mm");

        lblRegularHours = new JLabel("0.00 hours");
        lblOvertimeHours = new JLabel("0.00 hours");

        cmbStatus = new JComboBox<>(
                new String[]{"Present", "Absent", "Leave"});

        // FORM FIELDS
        addField(formPanel, "Attendance ID:", txtAttendanceId);

        addField(formPanel, "Employee:", cmbEmployee);

        addField(formPanel, "Attendance Date:", txtDate);

        addField(formPanel, "Time In:", txtTimeIn);

        addField(formPanel, "Time Out:", txtTimeOut);

        addField(formPanel, "Regular Hours:", lblRegularHours);

        addField(formPanel, "Overtime Hours:", lblOvertimeHours);

        addField(formPanel, "Status:", cmbStatus);

        mainPanel.add(formPanel, BorderLayout.NORTH);

        // BUTTONS
        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 10, 10));

        JButton btnAdd = new JButton("Add Attendance");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        JButton btnCalculate = new JButton("Calculate Hours");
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
        buttonPanel.add(btnCalculate);
        buttonPanel.add(btnClear);

        // SEARCH PANEL
        JPanel searchPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT));

        txtSearch = new JTextField(25);

        JButton btnSearch = new JButton("Search");
        JButton btnRefresh = new JButton("Refresh");

        searchPanel.add(new JLabel("Search Attendance:"));
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);
        searchPanel.add(btnRefresh);

        JPanel topPanel = new JPanel(new BorderLayout());

        topPanel.add(buttonPanel, BorderLayout.NORTH);
        topPanel.add(searchPanel, BorderLayout.SOUTH);

        mainPanel.add(topPanel, BorderLayout.CENTER);

        // ATTENDANCE TABLE
        String[] columns = {
            "Attendance ID",
            "Employee ID",
            "Employee Name",
            "Date",
            "Time In",
            "Time Out",
            "Regular Hours",
            "Overtime Hours",
            "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        attendanceTable = new JTable(tableModel);

        attendanceTable.setRowHeight(25);

        attendanceTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(attendanceTable);
        scrollPane.setPreferredSize(new Dimension(1000, 190));

        JPanel tablePanel = new JPanel(new BorderLayout());

        tablePanel.setBorder(
                BorderFactory.createTitledBorder(
                        "Attendance Records"));

        tablePanel.add(scrollPane, BorderLayout.CENTER);

        add(mainPanel, BorderLayout.CENTER);
        add(tablePanel, BorderLayout.SOUTH);

        // LOAD EMPLOYEES
        loadEmployees();

        // BUTTON ACTIONS
        btnAdd.addActionListener(e -> addAttendance());

        btnUpdate.addActionListener(e -> updateAttendance());

        btnDelete.addActionListener(e -> deleteAttendance());

        btnCalculate.addActionListener(e -> calculateAttendance());

        btnClear.addActionListener(e -> clearFields());

        btnSearch.addActionListener(e -> searchAttendance());

        btnRefresh.addActionListener(e -> loadAttendance());

        // TABLE SELECTION
        attendanceTable.getSelectionModel()
                .addListSelectionListener(e -> {

                    if (!e.getValueIsAdjusting()) {

                        int row = attendanceTable.getSelectedRow();

                        if (row >= 0) {
                            displaySelectedAttendance(row);
                        }
                    }
                });

        // LOAD RECORDS
        loadAttendance();

        setVisible(true);
    }

    // ADD FORM FIELD
    private void addField(
            JPanel panel, String label, JComponent component) {

        panel.add(new JLabel(label));
        panel.add(component);
    }

    // LOAD EMPLOYEES FROM DATABASE
    private void loadEmployees() {

        cmbEmployee.removeAllItems();
        employeeMap.clear();

        List<Employee> employees = employeeDAO.getAllEmployees();

        for (Employee employee : employees) {

            if ("Active".equalsIgnoreCase(employee.getStatus())) {

                String name = employee.getEmployeeId()
                        + " - " + employee.getFullName();

                cmbEmployee.addItem(name);

                employeeMap.put(
                        name, employee.getEmployeeId());
            }
        }
    }

    // GET SELECTED EMPLOYEE ID
    private int getSelectedEmployeeId() {

        String selected = (String) cmbEmployee.getSelectedItem();

        if (selected == null) {
            return -1;
        }

        return employeeMap.get(selected);
    }

    // PARSE TIME (accepts 7:00 and 07:00)
    private LocalTime parseTime(String text) {
        return LocalTime.parse(text,
                java.time.format.DateTimeFormatter.ofPattern("H:mm"));
    }

    // CALCULATE ATTENDANCE HOURS
    private void calculateAttendance() {

        try {

            if (!"Present".equals(cmbStatus.getSelectedItem())) {

                lblRegularHours.setText("0.00 hours");
                lblOvertimeHours.setText("0.00 hours");

                return;
            }

            LocalTime timeIn = parseTime(
                    txtTimeIn.getText().trim());

            LocalTime timeOut = parseTime(
                    txtTimeOut.getText().trim());

            Attendance attendance = new Attendance();

            attendance.setTimeIn(timeIn);
            attendance.setTimeOut(timeOut);

            attendance.calculateHours();

            lblRegularHours.setText(
                    String.format("%.2f hours",
                            attendance.getRegularHours()));

            lblOvertimeHours.setText(
                    String.format("%.2f hours",
                            attendance.getOvertimeHours()));

        } catch (Exception e) {

            JOptionPane.showMessageDialog(this,
                    "Invalid time! Use HH:mm format.\n"
                    + "Example: 08:00 and 17:00");
        }
    }

    // CREATE ATTENDANCE OBJECT
    private Attendance getAttendanceFromForm() {

        if (cmbEmployee.getSelectedItem() == null) {
            throw new IllegalArgumentException(
                    "Please select an employee.");
        }

        Attendance attendance = new Attendance();

        attendance.setEmployeeId(getSelectedEmployeeId());

        attendance.setAttendanceDate(
                LocalDate.parse(txtDate.getText().trim()));

        String status = cmbStatus.getSelectedItem().toString();

        attendance.setStatus(status);

        if ("Present".equals(status)) {

            LocalTime timeIn = parseTime(
                    txtTimeIn.getText().trim());

            LocalTime timeOut = parseTime(
                    txtTimeOut.getText().trim());

            attendance.setTimeIn(timeIn);
            attendance.setTimeOut(timeOut);

            attendance.calculateHours();

        } else {

            attendance.setTimeIn(null);
            attendance.setTimeOut(null);

            attendance.setRegularHours(0);
            attendance.setOvertimeHours(0);
        }

        return attendance;
    }

    // VALIDATE FORM
    private boolean validateForm() {

        if (getSelectedEmployeeId() <= 0) {

            JOptionPane.showMessageDialog(this,
                    "Please select an employee.");

            return false;
        }

        if (txtDate.getText().trim().isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "Please enter the attendance date.");

            return false;
        }

        try {

            LocalDate date = LocalDate.parse(
                    txtDate.getText().trim());

            if (date.isAfter(LocalDate.now())) {
                JOptionPane.showMessageDialog(this,
                        "Attendance date cannot be in the future.");
                return false;
            }

            getAttendanceFromForm();

            return true;

        } catch (Exception e) {

            JOptionPane.showMessageDialog(this,
                    "Invalid information!\n"
                    + "Date format: YYYY-MM-DD\n"
                    + "Time format: HH:mm");

            return false;
        }
    }

    // ADD ATTENDANCE
    private void addAttendance() {

        if (!validateForm()) {
            return;
        }

        Attendance attendance = getAttendanceFromForm();

        if (attendanceDAO.addAttendance(attendance)) {

            JOptionPane.showMessageDialog(this,
                    "Attendance added successfully!");

            clearFields();
            loadAttendance();

        } else {

            JOptionPane.showMessageDialog(this,
                    "Failed to add attendance.\n"
                    + "Check the database or duplicate attendance date.");
        }
    }

    // DISPLAY ALL ATTENDANCE
    private void loadAttendance() {

        tableModel.setRowCount(0);

        List<Attendance> records =
                attendanceDAO.getAllAttendance();

        for (Attendance a : records) {

            tableModel.addRow(new Object[]{

                a.getAttendanceId(),
                a.getEmployeeId(),
                a.getEmployeeName(),
                a.getAttendanceDate(),
                a.getTimeIn() == null ? "" : a.getTimeIn(),
                a.getTimeOut() == null ? "" : a.getTimeOut(),
                a.getRegularHours(),
                a.getOvertimeHours(),
                a.getStatus()

            });
        }
    }

    // DISPLAY SELECTED RECORD
    private void displaySelectedAttendance(int row) {

        txtAttendanceId.setText(
                tableModel.getValueAt(row, 0).toString());

        int employeeId = Integer.parseInt(
                tableModel.getValueAt(row, 1).toString());

        for (int i = 0; i < cmbEmployee.getItemCount(); i++) {

            String item = cmbEmployee.getItemAt(i);

            if (employeeMap.get(item) == employeeId) {
                cmbEmployee.setSelectedItem(item);
                break;
            }
        }

        txtDate.setText(
                tableModel.getValueAt(row, 3).toString());

        txtTimeIn.setText(
                tableModel.getValueAt(row, 4).toString());

        txtTimeOut.setText(
                tableModel.getValueAt(row, 5).toString());

        lblRegularHours.setText(
                tableModel.getValueAt(row, 6).toString()
                + " hours");

        lblOvertimeHours.setText(
                tableModel.getValueAt(row, 7).toString()
                + " hours");

        cmbStatus.setSelectedItem(
                tableModel.getValueAt(row, 8).toString());
    }

    // UPDATE ATTENDANCE
    private void updateAttendance() {

        if (txtAttendanceId.getText().isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "Please select an attendance record.");

            return;
        }

        if (!validateForm()) {
            return;
        }

        Attendance attendance = getAttendanceFromForm();

        attendance.setAttendanceId(
                Integer.parseInt(txtAttendanceId.getText()));

        if (attendanceDAO.updateAttendance(attendance)) {

            JOptionPane.showMessageDialog(this,
                    "Attendance updated successfully!");

            clearFields();
            loadAttendance();

        } else {

            JOptionPane.showMessageDialog(this,
                    "Failed to update attendance.");
        }
    }

    // DELETE ATTENDANCE
    private void deleteAttendance() {

        if (txtAttendanceId.getText().isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "Please select an attendance record.");

            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this record?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {

            int id = Integer.parseInt(
                    txtAttendanceId.getText());

            if (attendanceDAO.deleteAttendance(id)) {

                JOptionPane.showMessageDialog(this,
                        "Attendance deleted successfully!");

                clearFields();
                loadAttendance();

            } else {

                JOptionPane.showMessageDialog(this,
                        "Failed to delete attendance.");
            }
        }
    }

    // SEARCH ATTENDANCE
    private void searchAttendance() {

        String keyword = txtSearch.getText().trim();

        tableModel.setRowCount(0);

        List<Attendance> records =
                attendanceDAO.searchAttendance(keyword);

        for (Attendance a : records) {

            tableModel.addRow(new Object[]{

                a.getAttendanceId(),
                a.getEmployeeId(),
                a.getEmployeeName(),
                a.getAttendanceDate(),
                a.getTimeIn() == null ? "" : a.getTimeIn(),
                a.getTimeOut() == null ? "" : a.getTimeOut(),
                a.getRegularHours(),
                a.getOvertimeHours(),
                a.getStatus()

            });
        }

        if (records.isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "No attendance records found.");
        }
    }

    // CLEAR FORM
    private void clearFields() {

        txtAttendanceId.setText("");
        txtDate.setText("");
        txtTimeIn.setText("");
        txtTimeOut.setText("");

        if (cmbEmployee.getItemCount() > 0) {
            cmbEmployee.setSelectedIndex(0);
        }

        cmbStatus.setSelectedIndex(0);

        lblRegularHours.setText("0.00 hours");
        lblOvertimeHours.setText("0.00 hours");

        attendanceTable.clearSelection();
    }

    // MAIN METHOD FOR TESTING
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new AttendanceForm();
        });
    }
}

