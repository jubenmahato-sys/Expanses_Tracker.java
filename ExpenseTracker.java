package ExpenseTracker.lib;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class ExpenseTracker extends JFrame {

    private static final long serialVersionUID = 1L;

    private static final DateTimeFormatter TRANSACTION_DATE_TIME_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm:ss a");
    private static final String[] INCOME_CATEGORIES = {"Salary", "Business", "Investment", "Other"};
    private static final String[] EXPENSE_CATEGORIES = {
            "Food", "Shopping", "Transport", "Bills", "Rent",
            "Utilities", "Education", "Health", "Entertainment", "Other"
    };

    private final Color blue = new Color(35, 125, 220);
    private final Color background = new Color(245, 248, 252);

    private double income = 0;
    private double expenses = 0;

    private ArrayList<Transaction> transactions = new ArrayList<>();

    private JLabel incomeLabel;
    private JLabel expenseLabel;
    private JLabel balanceLabel;
    private JLabel countLabel;
    private JLabel currentUserLabel;

    private DefaultTableModel tableModel;
    private JComboBox<String> expenseMonthBox;
    private JTextField expenseYearField;
    private Integer expenseSearchMonth;
    private Integer expenseSearchYear;
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private CardLayout rootCardLayout;
    private JPanel rootPanel;
    private CardLayout authCardLayout;
    private JPanel authPanel;

    private transient AccountData currentAccount;

    @SuppressWarnings("this-escape")
    public ExpenseTracker() {
        setTitle("Expense Tracker Management System");
        setSize(1200, 750);
        setMinimumSize(new Dimension(900, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        rootCardLayout = new CardLayout();
        rootPanel = new JPanel(rootCardLayout);
        rootPanel.add(createAuthenticationPage(), "Authentication");
        rootPanel.add(createApplicationPage(), "Application");

        add(rootPanel, BorderLayout.CENTER);
        rootCardLayout.show(rootPanel, "Authentication");
    }

    private JPanel createApplicationPage() {
        JPanel application = new JPanel(new BorderLayout());
        application.add(createSidebar(), BorderLayout.WEST);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.add(createDashboard(), "Dashboard");
        mainPanel.add(createTransactionsPage(), "Transactions");
        mainPanel.add(createAboutPage(), "About");

        application.add(mainPanel, BorderLayout.CENTER);
        cardLayout.show(mainPanel, "Dashboard");
        return application;
    }

    private JPanel createAuthenticationPage() {
        JPanel page = new JPanel(new GridBagLayout());
        page.setBackground(background);

        authCardLayout = new CardLayout();
        authPanel = new JPanel(authCardLayout);
        authPanel.setPreferredSize(new Dimension(430, 620));
        authPanel.setMinimumSize(new Dimension(430, 620));
        authPanel.setMaximumSize(new Dimension(430, 620));
        authPanel.setOpaque(false);
        authPanel.add(createLoginPanel(), "Login");
        authPanel.add(createRegistrationPanel(), "Registration");

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.anchor = GridBagConstraints.CENTER;
        page.add(authPanel, constraints);
        authCardLayout.show(authPanel, "Login");
        return page;
    }

    private JPanel createLoginPanel() {
        JPanel card = createAuthCard("Welcome Back",
                "Sign in to manage your expense tracker.");

        JTextField emailField = createAuthTextField();
        JPasswordField passwordField = createAuthPasswordField();

        card.add(createAuthFieldLabel("Email"));
        card.add(emailField);
        card.add(Box.createVerticalStrut(16));
        card.add(createAuthFieldLabel("Password"));
        card.add(passwordField);
        card.add(Box.createVerticalStrut(25));

        JButton loginButton = createAuthButton("Sign In");
        loginButton.addActionListener(e ->
                login(emailField, passwordField));
        card.add(loginButton);
        card.add(Box.createVerticalStrut(18));

        JLabel prompt = new JLabel("New to Expense Tracker?");
        prompt.setAlignmentX(Component.CENTER_ALIGNMENT);
        prompt.setForeground(new Color(110, 118, 130));
        card.add(prompt);
        card.add(Box.createVerticalStrut(6));

        JButton registrationButton = createAuthLinkButton("Create an account");
        registrationButton.addActionListener(e ->
                authCardLayout.show(authPanel, "Registration"));
        card.add(registrationButton);
        return card;
    }

    private JPanel createRegistrationPanel() {
        JPanel card = createAuthCard("Create Account",
                "Register to start tracking your finances.");

        JTextField nameField = createAuthTextField();
        JTextField emailField = createAuthTextField();
        JPasswordField passwordField = createAuthPasswordField();
        JPasswordField confirmPasswordField = createAuthPasswordField();

        card.add(createAuthFieldLabel("Full Name"));
        card.add(nameField);
        card.add(Box.createVerticalStrut(12));
        card.add(createAuthFieldLabel("Email"));
        card.add(emailField);
        card.add(Box.createVerticalStrut(12));
        card.add(createAuthFieldLabel("Password"));
        card.add(passwordField);
        card.add(Box.createVerticalStrut(12));
        card.add(createAuthFieldLabel("Confirm Password"));
        card.add(confirmPasswordField);
        card.add(Box.createVerticalStrut(22));

        JButton registerButton = createAuthButton("Create Account");
        registerButton.addActionListener(e ->
                register(nameField, emailField, passwordField,
                        confirmPasswordField));
        card.add(registerButton);
        card.add(Box.createVerticalStrut(14));

        JLabel prompt = new JLabel("Already have an account?");
        prompt.setAlignmentX(Component.CENTER_ALIGNMENT);
        prompt.setForeground(new Color(110, 118, 130));
        card.add(prompt);
        card.add(Box.createVerticalStrut(6));

        JButton loginButton = createAuthLinkButton("Sign in");
        loginButton.addActionListener(e ->
                authCardLayout.show(authPanel, "Login"));
        card.add(loginButton);
        return card;
    }

    private JPanel createAuthCard(String titleText, String subtitleText) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(430, 620));
        card.setMinimumSize(new Dimension(430, 620));
        card.setMaximumSize(new Dimension(430, 620));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(225, 230, 238)),
                BorderFactory.createEmptyBorder(38, 42, 38, 42)));

        JLabel title = new JLabel(titleText);
        title.setFont(new Font("Arial", Font.BOLD, 27));
        title.setForeground(new Color(35, 45, 60));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel(subtitleText);
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setForeground(new Color(110, 118, 130));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(title);
        card.add(Box.createVerticalStrut(8));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(30));
        return card;
    }

    private JLabel createAuthFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 13));
        label.setForeground(new Color(65, 75, 90));
        label.setPreferredSize(new Dimension(320, 18));
        label.setMaximumSize(new Dimension(320, 18));
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        return label;
    }

    private JTextField createAuthTextField() {
        JTextField field = new JTextField();
        styleAuthField(field);
        return field;
    }

    private JPasswordField createAuthPasswordField() {
        JPasswordField field = new JPasswordField();
        styleAuthField(field);
        return field;
    }

    private void styleAuthField(JTextField field) {
        field.setPreferredSize(new Dimension(320, 42));
        field.setMaximumSize(new Dimension(320, 42));
        field.setFont(new Font("Arial", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(205, 211, 222)),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        field.setAlignmentX(Component.CENTER_ALIGNMENT);
    }

    private JButton createAuthButton(String text) {
        JButton button = new JButton(text);
        button.setPreferredSize(new Dimension(320, 44));
        button.setMaximumSize(new Dimension(320, 44));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setBackground(blue);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private JButton createAuthLinkButton(String text) {
        JButton button = new JButton(text);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setForeground(blue);
        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private void register(JTextField nameField, JTextField emailField,
                          JPasswordField passwordField,
                          JPasswordField confirmPasswordField) {
        String name = nameField.getText().trim();
        String email = normalizeEmail(emailField.getText());
        String password = new String(passwordField.getPassword());
        String confirmPassword =
                new String(confirmPasswordField.getPassword());

        if (name.isEmpty() || email.isEmpty()
                || password.isEmpty() || confirmPassword.isEmpty()) {
            showAuthError("Please complete every registration field.");
            return;
        }

        if (!email.contains("@") || !email.contains(".")) {
            showAuthError("Enter a valid email address.");
            return;
        }

        if (password.length() < 6) {
            showAuthError("Password must contain at least 6 characters.");
            return;
        }

        if (!password.equals(confirmPassword)) {
            showAuthError("Passwords do not match.");
            return;
        }

        try {
            createAccount(name, email, password);
            nameField.setText("");
            emailField.setText("");
            passwordField.setText("");
            confirmPasswordField.setText("");

            JOptionPane.showMessageDialog(this,
                    "Account created successfully. You can now sign in.",
                    "Registration Complete", JOptionPane.INFORMATION_MESSAGE);
            authCardLayout.show(authPanel, "Login");
        } catch (SQLIntegrityConstraintViolationException ex) {
            showAuthError("An account with this email already exists.");
        } catch (SQLException ex) {
            showDatabaseError(ex);
        }
    }

    private void login(JTextField emailField,
                       JPasswordField passwordField) {
        String email = normalizeEmail(emailField.getText());
        String password = new String(passwordField.getPassword());

        try {
            AccountData account = loadAccount(email, password);
            if (account == null) {
                showAuthError("Invalid email or password.");
                return;
            }

            currentUserLabel.setText("Welcome, " + account.name);
            currentAccount = account;
            income = currentAccount.income;
            expenses = currentAccount.expenses;
            transactions = currentAccount.transactions;
            updateDashboard();
            refreshTable();
            emailField.setText("");
            passwordField.setText("");
            rootCardLayout.show(rootPanel, "Application");
        } catch (SQLException ex) {
            showDatabaseError(ex);
        }
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }

    private void showAuthError(String message) {
        JOptionPane.showMessageDialog(this, message,
                "Authentication Error", JOptionPane.ERROR_MESSAGE);
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(215, 0));
        sidebar.setBackground(Color.WHITE);
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 12, 20, 12));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        JLabel logo = new JLabel("◉ EXPENSE TRACKER");
        logo.setFont(new Font("Arial", Font.BOLD, 17));
        logo.setForeground(blue);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(35));

        JButton dashboardButton = createNavButton("Dashboard");
        JButton transactionsButton = createNavButton("Transactions");
        JButton resetButton = createNavButton("Reset Transactions");
        JButton aboutButton = createNavButton("About");
        JButton logoutButton = createNavButton("Logout");

        sidebar.add(dashboardButton);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(transactionsButton);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(resetButton);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(aboutButton);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(logoutButton);

        dashboardButton.addActionListener(e ->
                cardLayout.show(mainPanel, "Dashboard"));

        transactionsButton.addActionListener(e -> {
            refreshTable();
            cardLayout.show(mainPanel, "Transactions");
        });

        resetButton.addActionListener(e -> resetTransactions());

        aboutButton.addActionListener(e ->
                cardLayout.show(mainPanel, "About"));

        logoutButton.addActionListener(e -> {
            currentAccount = null;
            authCardLayout.show(authPanel, "Login");
            rootCardLayout.show(rootPanel, "Authentication");
        });

        return sidebar;
    }

    private void resetTransactions() {
        int result = JOptionPane.showConfirmDialog(this,
                "Reset all transactions for the current user?",
                "Reset Transactions", JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (result != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            deleteTransactions(currentAccount.id);
            transactions.clear();
            income = 0;
            expenses = 0;
            currentAccount.income = 0;
            currentAccount.expenses = 0;

            updateDashboard();
            refreshTable();
            JOptionPane.showMessageDialog(this,
                    "All transactions have been reset.",
                    "Transactions Reset", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            showDatabaseError(ex);
        }
    }

    private JButton createNavButton(String text) {
        JButton button = new JButton(text);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setBackground(Color.WHITE);
        button.setForeground(new Color(65, 75, 90));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 10));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private JPanel createDashboard() {
        JPanel dashboard = new JPanel(new BorderLayout(15, 15));
        dashboard.setBackground(background);
        dashboard.setBorder(BorderFactory.createEmptyBorder(22, 22, 22, 22));

        JLabel heading = new JLabel("Dashboard");
        heading.setFont(new Font("Arial", Font.BOLD, 26));

        currentUserLabel = new JLabel("Welcome");
        currentUserLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        currentUserLabel.setForeground(new Color(110, 118, 130));

        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        titlePanel.setOpaque(false);
        titlePanel.add(heading);
        titlePanel.add(currentUserLabel);

        JButton addButton = new JButton("+ Add Transaction");
        addButton.setBackground(blue);
        addButton.setForeground(Color.WHITE);
        addButton.setFocusPainted(false);
        addButton.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        addButton.addActionListener(e -> addTransaction());

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(titlePanel, BorderLayout.WEST);
        header.add(addButton, BorderLayout.EAST);

        JPanel cards = new JPanel(new GridLayout(1, 4, 12, 12));
        cards.setOpaque(false);

        incomeLabel = new JLabel();
        expenseLabel = new JLabel();
        balanceLabel = new JLabel();
        countLabel = new JLabel();

        cards.add(createSummaryCard("Total Income", incomeLabel,
                new Color(65, 125, 220)));
        cards.add(createSummaryCard("Total Expenses", expenseLabel,
                new Color(220, 95, 135)));
        cards.add(createSummaryCard("Available Balance", balanceLabel,
                new Color(95, 165, 105)));
        cards.add(createSummaryCard("Transactions", countLabel,
                new Color(45, 165, 185)));

        JPanel top = new JPanel(new BorderLayout(12, 18));
        top.setOpaque(false);
        top.add(header, BorderLayout.NORTH);
        top.add(cards, BorderLayout.CENTER);

        JPanel charts = new JPanel(new BorderLayout());
        charts.setOpaque(false);

        JPanel donutPanel = createChartPanel("Expense Categories");
        donutPanel.add(new DonutChart(), BorderLayout.CENTER);

        charts.add(donutPanel, BorderLayout.CENTER);

        dashboard.add(top, BorderLayout.NORTH);
        dashboard.add(charts, BorderLayout.CENTER);

        updateDashboard();
        return dashboard;
    }

    private JPanel createSummaryCard(String title, JLabel value, Color valueColor) {
        JPanel card = new JPanel(new GridLayout(2, 1, 5, 5));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 234, 240)),
                BorderFactory.createEmptyBorder(16, 15, 16, 15)));

        JLabel name = new JLabel(title);
        name.setForeground(new Color(110, 118, 130));
        name.setFont(new Font("Arial", Font.PLAIN, 13));

        value.setFont(new Font("Arial", Font.BOLD, 21));
        value.setForeground(valueColor);

        card.add(name);
        card.add(value);
        return card;
    }

    private JPanel createChartPanel(String title) {
        JPanel panel = new JPanel(new BorderLayout(8, 12));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 234, 240)),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)));

        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Arial", Font.BOLD, 17));
        panel.add(heading, BorderLayout.NORTH);
        return panel;
    }

    private JPanel createTransactionsPage() {
        JPanel panel = new JPanel(new BorderLayout(12, 15));
        panel.setBackground(background);
        panel.setBorder(BorderFactory.createEmptyBorder(22, 22, 22, 22));

        JLabel title = new JLabel("Transaction History");
        title.setFont(new Font("Arial", Font.BOLD, 26));

        JButton addButton = new JButton("+ Add Transaction");
        addButton.setBackground(blue);
        addButton.setForeground(Color.WHITE);
        addButton.setFocusPainted(false);
        addButton.addActionListener(e -> addTransaction());

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(title, BorderLayout.WEST);
        header.add(addButton, BorderLayout.EAST);

        expenseMonthBox = new JComboBox<>(new String[]{
                "All Months", "January", "February", "March", "April",
                "May", "June", "July", "August", "September",
                "October", "November", "December"
        });
        expenseYearField = new JTextField(
                String.valueOf(LocalDateTime.now().getYear()), 4);

        JButton searchButton = new JButton("Search Expenses");
        searchButton.setBackground(blue);
        searchButton.setForeground(Color.WHITE);
        searchButton.setFocusPainted(false);
        searchButton.addActionListener(e -> searchExpenses());

        JButton clearSearchButton = new JButton("Clear Search");
        clearSearchButton.setFocusPainted(false);
        clearSearchButton.addActionListener(e -> clearExpenseSearch());

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        searchPanel.setOpaque(false);
        searchPanel.add(new JLabel("Month:"));
        searchPanel.add(expenseMonthBox);
        searchPanel.add(new JLabel("Year:"));
        searchPanel.add(expenseYearField);
        searchPanel.add(searchButton);
        searchPanel.add(clearSearchButton);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(header, BorderLayout.NORTH);
        top.add(searchPanel, BorderLayout.SOUTH);

        String[] columns = {"Type", "Amount (Rs.)", "Category", "Date & Time"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(tableModel);
        table.setRowHeight(34);
        table.setFont(new Font("Arial", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        table.setSelectionBackground(new Color(220, 235, 250));

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        refreshTable();
        return panel;
    }

    private void searchExpenses() {
        try {
            int year = Integer.parseInt(expenseYearField.getText().trim());
            int currentYear = LocalDateTime.now().getYear();

            if (year < 1900 || year > currentYear) {
                throw new IllegalArgumentException();
            }

            expenseSearchMonth =
                    expenseMonthBox.getSelectedIndex() == 0
                            ? null : expenseMonthBox.getSelectedIndex();
            expenseSearchYear = year;
            refreshTable();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this,
                    "Enter a valid year between 1900 and "
                            + LocalDateTime.now().getYear() + ".",
                    "Invalid Year", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearExpenseSearch() {
        expenseSearchMonth = null;
        expenseSearchYear = null;
        expenseMonthBox.setSelectedIndex(0);
        expenseYearField.setText(
                String.valueOf(LocalDateTime.now().getYear()));
        refreshTable();
    }

    private JPanel createAboutPage() {
        JPanel panel = new JPanel(new GridLayout(3, 1, 8, 8));
        panel.setBackground(Color.WHITE);

        JLabel title = new JLabel("Expense Tracker Management System",
                SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 25));

        JLabel technology = new JLabel("Developed using Core Java and Java Swing",
                SwingConstants.CENTER);
        JLabel description = new JLabel(
                "Manage income, expenses and transaction records.",
                SwingConstants.CENTER);

        panel.add(title);
        panel.add(technology);
        panel.add(description);
        return panel;
    }

    private void addTransaction() {
        JComboBox<String> typeBox =
                new JComboBox<>(new String[]{"Income", "Expense"});
        JComboBox<String> categoryBox = new JComboBox<>();
        JTextField amountField = new JTextField(15);

        typeBox.addActionListener(e ->
                updateCategoryOptions(categoryBox, (String) typeBox.getSelectedItem()));
        updateCategoryOptions(categoryBox, "Income");

        JPanel form = new JPanel(new GridLayout(3, 2, 10, 10));
        form.add(new JLabel("Transaction Type:"));
        form.add(typeBox);
        form.add(new JLabel("Category:"));
        form.add(categoryBox);
        form.add(new JLabel("Amount (Rs.):"));
        form.add(amountField);

        int result = JOptionPane.showConfirmDialog(
                this, form, "Add New Transaction",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            double amount = Double.parseDouble(amountField.getText().trim());

            if (!Double.isFinite(amount) || amount <= 0) {
                throw new IllegalArgumentException();
            }

            String type = (String) typeBox.getSelectedItem();
            String category = (String) categoryBox.getSelectedItem();

            if (category == null) {
                throw new IllegalArgumentException("No category selected");
            }

            if ("Expense".equals(type) && amount > (income - expenses)) {
                JOptionPane.showMessageDialog(this,
                        "You don't have enough balance",
                        "Insufficient Balance", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Transaction transaction =
                    new Transaction(type, amount, category);
            saveTransaction(currentAccount.id, transaction);
            transactions.add(transaction);

            if ("Income".equals(type)) {
                income += amount;
            } else {
                expenses += amount;
            }

            currentAccount.income = income;
            currentAccount.expenses = expenses;
            updateDashboard();
            refreshTable();

            JOptionPane.showMessageDialog(this,
                    "Transaction added successfully!",
                    "Success", JOptionPane.INFORMATION_MESSAGE);

        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this,
                    "Enter a valid amount greater than zero.",
                    "Invalid Input", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            showDatabaseError(ex);
        }
    }

    private void updateCategoryOptions(JComboBox<String> categoryBox, String transactionType) {
        categoryBox.removeAllItems();
        if ("Income".equals(transactionType)) {
            for (String category : INCOME_CATEGORIES) {
                categoryBox.addItem(category);
            }
        } else {
            for (String category : EXPENSE_CATEGORIES) {
                categoryBox.addItem(category);
            }
        }
    }

    private void updateDashboard() {
        if (incomeLabel == null) {
            return;
        }

        incomeLabel.setText(formatMoney(income));
        expenseLabel.setText(formatMoney(expenses));
        balanceLabel.setText(formatMoney(income - expenses));
        countLabel.setText(String.valueOf(transactions.size()));

        if (mainPanel != null) {
            mainPanel.repaint();
        }
    }

    private String formatMoney(double amount) {
        return String.format("Rs. %,.2f", amount);
    }

    private void refreshTable() {
        if (tableModel == null) {
            return;
        }

        tableModel.setRowCount(0);
        for (Transaction transaction : transactions) {
            boolean expenseSearchActive =
                    expenseSearchMonth != null || expenseSearchYear != null;

            if (expenseSearchActive
                    && !"Expense".equals(transaction.type)) {
                continue;
            }

            if (expenseSearchYear != null
                    && transaction.dateTime.getYear() != expenseSearchYear) {
                continue;
            }

            if (expenseSearchMonth != null
                    && transaction.dateTime.getMonthValue()
                    != expenseSearchMonth) {
                continue;
            }

            tableModel.addRow(new Object[]{
                    transaction.type,
                    String.format("%,.2f", transaction.amount),
                    transaction.category,
                    transaction.dateTime.format(TRANSACTION_DATE_TIME_FORMAT)
            });
        }
    }

    private void createAccount(String name, String email, String password)
            throws SQLException {
        String sql = "INSERT INTO users (full_name, email, password) "
                + "VALUES (?, ?, ?)";

        try (Connection connection = openDatabaseConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);
            statement.setString(2, email);
            statement.setString(3, password);
            statement.executeUpdate();
        }
    }

    private AccountData loadAccount(String email, String password)
            throws SQLException {
        String accountSql =
                "SELECT id, full_name, password FROM users WHERE email = ?";

        try (Connection connection = openDatabaseConnection();
             PreparedStatement accountStatement =
                     connection.prepareStatement(accountSql)) {
            accountStatement.setString(1, email);

            try (ResultSet accountResult = accountStatement.executeQuery()) {
                if (!accountResult.next()
                        || !password.equals(accountResult.getString("password"))) {
                    return null;
                }

                AccountData account = new AccountData(
                        accountResult.getInt("id"),
                        accountResult.getString("full_name"));
                loadTransactions(connection, account);
                return account;
            }
        }
    }

    private void loadTransactions(Connection connection, AccountData account)
            throws SQLException {
        String sql = "SELECT transaction_type, amount, category, transaction_date "
                + "FROM transactions WHERE user_id = ? "
                + "ORDER BY transaction_date, id";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, account.id);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    String type = result.getString("transaction_type");
                    double amount = result.getDouble("amount");
                    String category = result.getString("category");
                    LocalDateTime dateTime =
                            result.getTimestamp("transaction_date").toLocalDateTime();
                    account.transactions.add(
                            new Transaction(type, amount, category, dateTime));

                    if ("Income".equals(type)) {
                        account.income += amount;
                    } else {
                        account.expenses += amount;
                    }
                }
            }
        }
    }

    private void saveTransaction(int userId, Transaction transaction)
            throws SQLException {
        String sql = "INSERT INTO transactions "
                + "(user_id, transaction_type, amount, category, transaction_date) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = openDatabaseConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.setString(2, transaction.type);
            statement.setDouble(3, transaction.amount);
            statement.setString(4, transaction.category);
            statement.setTimestamp(5,
                    Timestamp.valueOf(transaction.dateTime));
            statement.executeUpdate();
        }
    }

    private void deleteTransactions(int userId) throws SQLException {
        String sql = "DELETE FROM transactions WHERE user_id = ?";

        try (Connection connection = openDatabaseConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.executeUpdate();
        }
    }

    private Connection openDatabaseConnection() throws SQLException {
        Connection connection = DBConnection.getConnection();
        if (connection == null) {
            throw new SQLException("Unable to connect to the SQL database.");
        }
        return connection;
    }

    private void showDatabaseError(SQLException exception) {
        exception.printStackTrace();
        JOptionPane.showMessageDialog(this,
                "Database operation failed. Please check the SQL database.",
                "Database Error", JOptionPane.ERROR_MESSAGE);
    }

    private static class Transaction {
        private final String type;
        private final double amount;
        private final String category;
        private final LocalDateTime dateTime;

        private Transaction(String type, double amount, String category) {
            this.type = type;
            this.amount = amount;
            this.category = category;
            this.dateTime = LocalDateTime.now();
        }

        private Transaction(String type, double amount, String category,
                            LocalDateTime dateTime) {
            this.type = type;
            this.amount = amount;
            this.category = category;
            this.dateTime = dateTime;
        }

    }

    private static class AccountData {
        private final int id;
        private final String name;
        private double income;
        private double expenses;
        private final ArrayList<Transaction> transactions = new ArrayList<>();

        private AccountData(int id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    private class DonutChart extends JPanel {
        private static final long serialVersionUID = 1L;

        private final Color[] colors = {
                new Color(100, 220, 190),
                new Color(200, 210, 60),
                new Color(250, 190, 50),
                new Color(220, 120, 100),
                new Color(70, 140, 230),
                new Color(170, 100, 210),
                new Color(80, 180, 200),
                new Color(230, 150, 100),
                new Color(130, 190, 90),
                new Color(140, 140, 140)
        };

        private final String[] names = EXPENSE_CATEGORIES;

        DonutChart() {
            setBackground(Color.WHITE);
            setPreferredSize(new Dimension(400, 350));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            Map<String, Double> totals = new HashMap<>();
            for (String name : names) {
                totals.put(name, 0.0);
            }
            for (Transaction transaction : transactions) {
                if ("Expense".equals(transaction.type)
                        && totals.containsKey(transaction.category)) {
                    totals.put(transaction.category,
                            totals.get(transaction.category) + transaction.amount);
                }
            }

            double[] values = new double[names.length];
            double total = 0;
            for (int i = 0; i < names.length; i++) {
                values[i] = totals.get(names[i]);
                total += values[i];
            }

            int size = Math.min(190, Math.max(120, getHeight() - 90));
            int x = 12;
            int y = Math.max(20, (getHeight() - size) / 2);
            int angle = 0;

            for (int i = 0; i < values.length; i++) {
                int arc = total == 0 ? 0 : (int) Math.round(values[i] / total * 360);
                g.setColor(colors[i]);
                g.fillArc(x, y, size, size, angle, arc);
                angle += arc;

                int legendY = 38 + i * 28;
                int legendX = size + 38;
                g.fillRoundRect(legendX, legendY, 12, 12, 4, 4);
                g.setColor(new Color(65, 72, 82));
                g.drawString(names[i] + "  Rs. " + (int) values[i],
                        legendX + 20, legendY + 11);
            }

            g.setColor(Color.WHITE);
            int hole = size / 2;
            g.fillOval(x + size / 4, y + size / 4, hole, hole);
            g.dispose();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ExpenseTracker app = new ExpenseTracker();
            app.setVisible(true);
        });
    }
}
