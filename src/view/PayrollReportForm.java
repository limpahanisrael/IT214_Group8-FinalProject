
package view;

import dao.PayrollDAO;
import model.Payroll;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PayrollReportForm extends JFrame {

    private JTable payrollTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    private final PayrollDAO payrollDAO = new PayrollDAO();

    public PayrollReportForm() {

        setTitle("Payroll Reports");
        setSize(1200, 550);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        createForm();
        loadPayrollReports();
    }

    private void createForm() {

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));

        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        JLabel title = new JLabel("PAYROLL REPORTS");
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setHorizontalAlignment(SwingConstants.CENTER);

        mainPanel.add(title, BorderLayout.NORTH);

        // SEARCH AND REFRESH PANEL
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        searchField = new JTextField(20);

        JButton searchButton = new JButton("Search");
        JButton refreshButton = new JButton("Refresh");

        searchPanel.add(new JLabel("Employee Name or ID:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(refreshButton);

        // TABLE
        tableModel = new DefaultTableModel(
                new String[]{
                    "Payroll ID",
                    "Employee ID",
                    "Employee Name",
                    "Period Start",
                    "Period End",
                    "Regular Hours",
                    "Overtime Hours",
                    "Hourly Rate",
                    "OT Multiplier",
                    "Gross Pay",
                    "Deductions",
                    "Net Pay",
                    "Generated Date"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        payrollTable = new JTable(tableModel);
        payrollTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        JScrollPane scrollPane = new JScrollPane(payrollTable);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(title, BorderLayout.NORTH);
        topPanel.add(searchPanel, BorderLayout.SOUTH);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        add(mainPanel);

        searchButton.addActionListener(e -> searchPayroll());
        refreshButton.addActionListener(e -> {
            searchField.setText("");
            loadPayrollReports();
        });
    }

    // LOAD ALL PAYROLL RECORDS
    private void loadPayrollReports() {

        tableModel.setRowCount(0);

        List<Payroll> payrollList =
                payrollDAO.getAllPayroll();

        displayPayrollRecords(payrollList);
    }

    // SEARCH PAYROLL RECORDS
    private void searchPayroll() {

        String keyword = searchField.getText().trim();

        List<Payroll> payrollList =
                payrollDAO.searchPayroll(keyword);

        tableModel.setRowCount(0);

        displayPayrollRecords(payrollList);
    }

    // DISPLAY PAYROLL RECORDS
    private void displayPayrollRecords(List<Payroll> payrollList) {

        for (Payroll payroll : payrollList) {

            tableModel.addRow(new Object[]{
                payroll.getPayrollId(),
                payroll.getEmployeeId(),
                payroll.getEmployeeName(),
                payroll.getPeriodStart(),
                payroll.getPeriodEnd(),
                payroll.getRegularHours(),
                payroll.getOvertimeHours(),
                payroll.getHourlyRate(),
                payroll.getOvertimeMultiplier(),
                payroll.getGrossPay(),
                payroll.getDeductions(),
                payroll.getNetPay(),
                payroll.getGeneratedDate()
            });
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new PayrollReportForm().setVisible(true);
        });
    }
}
