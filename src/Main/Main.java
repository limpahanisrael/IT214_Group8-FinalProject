package Main;

import view.EmployeeForm;
import view.AttendanceForm;
import view.SalaryRateForm;
import view.PayrollForm;
import view.PayrollReportForm;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.function.Supplier;

public class Main extends JFrame {

    private final Color DARK_BLUE = new Color(25, 42, 86);
    private final Color LIGHT_BACKGROUND = new Color(245, 247, 250);
    private final Color WHITE = Color.WHITE;

    public Main() {

        setTitle("Employee Payroll Management System");
        setSize(1050, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        createDashboard();
    }

    private void createDashboard() {

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(LIGHT_BACKGROUND);

        // HEADER
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(DARK_BLUE);
        header.setBorder(
                BorderFactory.createEmptyBorder(25, 30, 25, 30)
        );

        JLabel systemTitle = new JLabel(
                "EMPLOYEE PAYROLL MANAGEMENT SYSTEM"
        );

        systemTitle.setFont(new Font("Arial", Font.BOLD, 24));
        systemTitle.setForeground(WHITE);

        JLabel subtitle = new JLabel(
                "Manage employees, attendance, salary rates and payroll"
        );

        subtitle.setFont(new Font("Arial", Font.PLAIN, 13));
        subtitle.setForeground(new Color(220, 225, 235));

        JPanel titlePanel = new JPanel(new GridLayout(2, 1, 0, 5));
        titlePanel.setOpaque(false);

        titlePanel.add(systemTitle);
        titlePanel.add(subtitle);

        header.add(titlePanel, BorderLayout.WEST);

        JLabel dateLabel = new JLabel(
                LocalDate.now().format(
                        DateTimeFormatter.ofPattern("MMMM dd, yyyy")
                )
        );

        dateLabel.setFont(new Font("Arial", Font.BOLD, 14));
        dateLabel.setForeground(WHITE);

        header.add(dateLabel, BorderLayout.EAST);

        mainPanel.add(header, BorderLayout.NORTH);

        // DASHBOARD CONTENT
        JPanel contentPanel = new JPanel(new BorderLayout(15, 15));
        contentPanel.setBackground(LIGHT_BACKGROUND);
        contentPanel.setBorder(
                BorderFactory.createEmptyBorder(30, 35, 30, 35)
        );

        JLabel welcomeLabel = new JLabel("Welcome to the Dashboard");
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 25));
        welcomeLabel.setForeground(DARK_BLUE);

        JLabel instructionLabel = new JLabel(
                "Select a module below to continue."
        );

        instructionLabel.setFont(new Font("Arial", Font.PLAIN, 15));
        instructionLabel.setForeground(Color.DARK_GRAY);

        JPanel welcomePanel = new JPanel(new GridLayout(2, 1, 0, 8));
        welcomePanel.setOpaque(false);
        welcomePanel.add(welcomeLabel);
        welcomePanel.add(instructionLabel);

        contentPanel.add(welcomePanel, BorderLayout.NORTH);

        // MODULE BUTTONS
        JPanel modulesPanel = new JPanel(new GridLayout(2, 3, 20, 20));
        modulesPanel.setBackground(LIGHT_BACKGROUND);
        modulesPanel.setBorder(
                BorderFactory.createEmptyBorder(30, 0, 20, 0)
        );

        JButton employeeButton = createModuleButton(
                "EMPLOYEE MANAGEMENT",
                "Add, update and manage employee records"
        );

        JButton attendanceButton = createModuleButton(
                "ATTENDANCE MANAGEMENT",
                "Record and manage employee attendance"
        );

        JButton salaryButton = createModuleButton(
                "SALARY RATE MANAGEMENT",
                "Manage employee hourly salary rates"
        );

        JButton payrollButton = createModuleButton(
                "GENERATE PAYROLL",
                "Calculate employee salaries"
        );

        JButton reportsButton = createModuleButton(
                "PAYROLL REPORTS",
                "View and search payroll records"
        );

        JButton exitButton = createModuleButton(
                "EXIT SYSTEM",
                "Close the payroll application"
        );

        modulesPanel.add(employeeButton);
        modulesPanel.add(attendanceButton);
        modulesPanel.add(salaryButton);
        modulesPanel.add(payrollButton);
        modulesPanel.add(reportsButton);
        modulesPanel.add(exitButton);

        contentPanel.add(modulesPanel, BorderLayout.CENTER);

        mainPanel.add(contentPanel, BorderLayout.CENTER);

        // FOOTER
        JPanel footer = new JPanel();
        footer.setBackground(DARK_BLUE);
        footer.setBorder(
                BorderFactory.createEmptyBorder(15, 10, 15, 10)
        );

        JLabel footerLabel = new JLabel(
                "Employee Payroll Management System | Desktop Application"
        );

        footerLabel.setForeground(WHITE);
        footerLabel.setFont(new Font("Arial", Font.PLAIN, 12));

        footer.add(footerLabel);

        mainPanel.add(footer, BorderLayout.SOUTH);

        add(mainPanel);

        // BUTTON ACTIONS
        employeeButton.addActionListener(e -> open(() -> new EmployeeForm()));
        attendanceButton.addActionListener(e -> open(() -> new AttendanceForm()));
        salaryButton.addActionListener(e -> open(() -> new SalaryRateForm()));
        payrollButton.addActionListener(e -> open(() -> new PayrollForm()));
        reportsButton.addActionListener(e -> open(() -> new PayrollReportForm()));

        exitButton.addActionListener(e -> exitSystem());
    }

    // CREATE DASHBOARD BUTTON
    private JButton createModuleButton(
            String title,
            String description) {

        JButton button = new JButton();

        button.setLayout(new BorderLayout(5, 10));
        button.setBackground(WHITE);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(220, 225, 235), 1
                        ),
                        BorderFactory.createEmptyBorder(
                                20, 15, 20, 15
                        )
                )
        );

        JLabel titleLabel = new JLabel(
                "<html><div style='text-align:center;'>"
                + title +
                "</div></html>"
        );

        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setForeground(DARK_BLUE);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel descriptionLabel = new JLabel(
                "<html><div style='text-align:center;'>"
                + description +
                "</div></html>"
        );

        descriptionLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        descriptionLabel.setForeground(Color.DARK_GRAY);
        descriptionLabel.setHorizontalAlignment(SwingConstants.CENTER);

        button.add(titleLabel, BorderLayout.CENTER);
        button.add(descriptionLabel, BorderLayout.SOUTH);

        return button;
    }

    // OPEN SELECTED FORM (shows an error dialog if it fails)
    private void open(Supplier<JFrame> supplier) {

        try {
            JFrame form = supplier.get();
            form.setLocationRelativeTo(this);
            form.setVisible(true);

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(
                    this,
                    "Could not open form:\n" + ex
            );
        }
    }

    // EXIT SYSTEM
    private void exitSystem() {

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to exit the system?",
                "Exit Confirmation",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }

    // MAIN METHOD
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new Main().setVisible(true);
        });
    }
}