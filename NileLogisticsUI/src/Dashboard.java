import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.Locale;

public class Dashboard extends JFrame {

    String empId, role, branch, name;
    JTabbedPane tabs;
    LoginForm loginForm; // reference so logout can show it again instead of creating a new one

    public Dashboard(String empId, String name, String role, String branch, LoginForm loginForm) {
        this.empId = empId;
        this.name = name;
        this.role = role;
        this.branch = branch;
        this.loginForm = loginForm;

        // Show landing page first before the main dashboard
        showLandingPage();

        // Ensure database tables exist safely upon system initialization
        initDatabaseEcosystem();

        setTitle("Nile Logistics ERP – " + name + " [" + role + "]");
        setSize(1200, 750);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // Top bar configuration
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(33, 37, 41));
        topBar.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JLabel lblUser = new JLabel("<html><font color='white'>User: " + name + " | Role: " + role + " | Branch: " + branch + "</font></html>");
        lblUser.setFont(new Font("SansSerif", Font.BOLD, 14));

        JButton btnNotif = new JButton("Notifications");
        btnNotif.addActionListener(e -> showNotifications());

        JPanel rightBar = new JPanel();
        rightBar.setOpaque(false);
        rightBar.add(btnNotif);

        JButton btnLogout = new JButton("Logout");
        btnLogout.addActionListener(e -> {
            dispose();
            loginForm.txtId.setText("");
            loginForm.txtPassword.setText("");
            loginForm.setVisible(true);
        });
        rightBar.add(btnLogout);

        topBar.add(lblUser, BorderLayout.WEST);
        topBar.add(rightBar, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        // Core App Workspaces with explicitly tagged identification strings
        tabs = new JTabbedPane();
        tabs.addTab("Employees", createEntryPanel("EMPLOYEES", "Staff Directory"));
        tabs.addTab("Attendance", createEntryPanel("ATTENDANCE", "Weekly Attendance Matrix"));

        // ALL roles can access Sales — employees can post their own sales
        tabs.addTab("Sales", createEntryPanel("SALES", "Sales Transactions"));

        if (!role.equals("STAFF")) {
            tabs.addTab("Clients", createEntryPanel("CLIENTS", "Client Relations"));
            tabs.addTab("Branch Suppliers", createEntryPanel("SUPPLIERS", "Procurement Logistics"));
            tabs.addTab("Finance & Payroll", createEntryPanel("FINANCE", "Treasury & Payments"));
        }

        add(tabs, BorderLayout.CENTER);

        // Safe automated background table content synchronization loop (fires every 10 seconds)
        new Timer(10000, e -> refreshCurrentTab()).start();

        setVisible(true);
    }

    // ── LANDING PAGE: Group Members Splash Screen ──
    private void showLandingPage() {
        JDialog landing = new JDialog();
        landing.setTitle("Nile Logistics ERP – Group 3");
        landing.setSize(720, 600);
        landing.setLocationRelativeTo(null);
        landing.setModal(true);
        landing.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(18, 30, 50));

        // Header
        JPanel headerPanel = new JPanel(new GridBagLayout());
        headerPanel.setBackground(new Color(18, 30, 50));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(30, 20, 10, 20));

        JLabel lblTitle = new JLabel("NILE LOGISTICS ERP SYSTEM", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 22));
        lblTitle.setForeground(new Color(52, 152, 219));

        JLabel lblSubtitle = new JLabel("Developed By:", SwingConstants.CENTER);
        lblSubtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        lblSubtitle.setForeground(Color.LIGHT_GRAY);

        JLabel lblGroup = new JLabel("GROUP 3", SwingConstants.CENTER);
        lblGroup.setFont(new Font("Arial", Font.BOLD, 28));
        lblGroup.setForeground(new Color(46, 204, 113));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 0; gbc.insets = new Insets(5, 0, 5, 0);
        headerPanel.add(lblTitle, gbc);
        gbc.gridy = 1;
        headerPanel.add(lblSubtitle, gbc);
        gbc.gridy = 2;
        headerPanel.add(lblGroup, gbc);

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Members table
        String[] columns = {"NAME", "REG No.", "STD No."};
        Object[][] data = {
            {"BALIKOOWA SULAIMAN",        "25/U/03705/PS",  "2500703705"},
            {"TEBAJANGA TAIBU",           "25/U/04120/PSA", "2500704120"},
            {"BEHAISA PRIMO",             "25/U/03712/PSA", "2500703712"},
            {"LUFAANANA SEMEI SEAN",      "25/U/03856/PSA", "2500703856"},
            {"PAUL ORODE",                "25/U/04074/PSA", "2500704074"},
            {"MUTAKUBWA SHALIFU",         "25/U/03924/PSA", "2500703924"},
            {"NAKIRYA JULIANA SANA",      "25/U/03979/PS",  "2500703979"},
            {"LOKELLO LUKE",              "25/U/03846/PS",  "2500703846"},
            {"ASONI JUDITH HOPE",         "25/U/03669/PS",  "2500703669"},
            {"NYENDE ASHRAF YUSUF MUMTAZ","25/U/04047/PSA", "2500704047"}
        };

        DefaultTableModel tableModel = new DefaultTableModel(data, columns) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable membersTable = new JTable(tableModel);
        membersTable.setRowHeight(32);
        membersTable.setFont(new Font("Arial", Font.PLAIN, 13));
        membersTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        membersTable.getTableHeader().setBackground(new Color(33, 97, 140));
        membersTable.getTableHeader().setForeground(Color.WHITE);
        membersTable.setBackground(new Color(26, 42, 68));
        membersTable.setForeground(Color.WHITE);
        membersTable.setGridColor(new Color(52, 73, 94));
        membersTable.setSelectionBackground(new Color(52, 152, 219));

        // Alternating row colors
        membersTable.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                if (!sel) {
                    setBackground(r % 2 == 0 ? new Color(26, 42, 68) : new Color(31, 50, 80));
                    setForeground(Color.WHITE);
                }
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return this;
            }
        });

        JScrollPane scrollPane = new JScrollPane(membersTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 30));
        scrollPane.getViewport().setBackground(new Color(26, 42, 68));
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // Footer with Continue button
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footerPanel.setBackground(new Color(18, 30, 50));
        footerPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 20, 0));

        JButton btnContinue = new JButton("  Enter ERP System  ");
        btnContinue.setFont(new Font("Arial", Font.BOLD, 14));
        btnContinue.setBackground(new Color(46, 204, 113));
        btnContinue.setForeground(Color.WHITE);
        btnContinue.setFocusPainted(false);
        btnContinue.setBorderPainted(false);
        btnContinue.setPreferredSize(new Dimension(220, 44));
        btnContinue.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnContinue.addActionListener(e -> landing.dispose());
        footerPanel.add(btnContinue);

        mainPanel.add(footerPanel, BorderLayout.SOUTH);

        landing.setContentPane(mainPanel);
        landing.setVisible(true);
    }

    private void initDatabaseEcosystem() {
        String attendanceSQL = "CREATE TABLE IF NOT EXISTS ATTENDANCE (" +
                               "emp_id VARCHAR(10), work_day VARCHAR(20), " +
                               "status VARCHAR(10), week_date DATE, PRIMARY KEY(emp_id, week_date, work_day))";

        String notifSQL = "CREATE TABLE IF NOT EXISTS NOTIFICATIONS (" +
                          "id INT AUTO_INCREMENT PRIMARY KEY, emp_id VARCHAR(10), " +
                          "message TEXT, is_read BOOLEAN DEFAULT FALSE, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)";

        String financeSQL = "CREATE TABLE IF NOT EXISTS FINANCE_LOG (" +
                            "id INT AUTO_INCREMENT PRIMARY KEY, payee_id VARCHAR(20), amount INT, " +
                            "type VARCHAR(50), paid_by VARCHAR(20), branch_id VARCHAR(10), date TIMESTAMP DEFAULT CURRENT_TIMESTAMP)";

        String budgetSQL = "CREATE TABLE IF NOT EXISTS BRANCH_BUDGET (" +
                           "branch_id VARCHAR(10) PRIMARY KEY, balance INT DEFAULT 50000000)";

        // SALES_LOG table: tracks each individual sale entry made by employees
        String salesLogSQL = "CREATE TABLE IF NOT EXISTS SALES_LOG (" +
                             "id INT AUTO_INCREMENT PRIMARY KEY, emp_id VARCHAR(10), client_id VARCHAR(20), " +
                             "amount BIGINT, branch_id VARCHAR(10), sale_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP)";

        executeUpdate(attendanceSQL, new Object[]{});
        executeUpdate(notifSQL, new Object[]{});
        executeUpdate(financeSQL, new Object[]{});
        executeUpdate(budgetSQL, new Object[]{});
        executeUpdate(salesLogSQL, new Object[]{});

        // Seed core operational regional business hub budgets if absent
        executeUpdate("INSERT IGNORE INTO BRANCH_BUDGET VALUES ('BR-01', 50000000), ('BR-02', 50000000), ('BR-03', 50000000)", new Object[]{});
    }

    // ── 1. EMPLOYEE & STAFF DIRECTORY WORKSPACE ──
    JPanel buildEmployeePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        String sql;
        String[] cols;
        Object[] params;

        if (role.equals("STAFF")) {
            sql = "SELECT emp_id, first_name, last_name, branch_id, role FROM NILE_EMPLOYEE WHERE branch_id=?";
            cols = new String[]{"ID", "First Name", "Last Name", "Branch", "Role"};
            params = new Object[]{branch};
        } else if (role.equals("BIG BOSS")) {
            sql = "SELECT emp_id, first_name, last_name, branch_id, role, salary FROM NILE_EMPLOYEE";
            cols = new String[]{"ID", "First Name", "Last Name", "Branch", "Role", "Salary"};
            params = new Object[]{};
        } else {
            sql = "SELECT emp_id, first_name, last_name, branch_id, role, salary FROM NILE_EMPLOYEE WHERE branch_id=?";
            cols = new String[]{"ID", "First Name", "Last Name", "Branch", "Role", "Salary"};
            params = new Object[]{branch};
        }

        panel.add(tablePane(runQuery(sql, cols, params)), BorderLayout.CENTER);

        if (!role.equals("STAFF")) {
            JPanel tools = new JPanel(new FlowLayout(FlowLayout.LEFT));
            tools.setBorder(BorderFactory.createTitledBorder("Administrative Actions"));

            if (role.equals("BIG BOSS")) {
                JButton btnAdd = new JButton("Hire New Employee");
                btnAdd.addActionListener(e -> showAddEmployeeDialog());
                tools.add(btnAdd);

                JButton btnMove = new JButton("Reallocate Branch");
                btnMove.addActionListener(e -> {
                    String id = JOptionPane.showInputDialog("Enter Target Employee ID:");
                    String br = JOptionPane.showInputDialog("Move to Destination Branch (e.g., BR-02):");
                    if (id != null && br != null) {
                        executeUpdate("UPDATE NILE_EMPLOYEE SET branch_id=? WHERE emp_id=?", new Object[]{br, id});
                        refreshCurrentTab();
                    }
                });
                tools.add(btnMove);
            }

            JButton btnSal = new JButton("Modify Salary Base");
            btnSal.addActionListener(e -> {
                String id = JOptionPane.showInputDialog("Employee ID:");
                String s = JOptionPane.showInputDialog("New Salary Amount (UGX):");
                if (id != null && s != null) {
                    executeUpdate("UPDATE NILE_EMPLOYEE SET salary=? WHERE emp_id=?", new Object[]{s, id});
                    refreshCurrentTab();
                }
            });
            tools.add(btnSal);
            panel.add(tools, BorderLayout.SOUTH);
        }
        return panel;
    }

    // ── 2. ATTENDANCE PANEL: STAFF checks in; MANAGER/BIG BOSS views attendance with checkboxes ──
    JPanel buildAttendancePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        String today = LocalDate.now().getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ENGLISH);

        JLabel lblToday = new JLabel("System Log Tracker - Current Day: " + today, SwingConstants.CENTER);
        lblToday.setFont(new Font("Arial", Font.BOLD, 15));
        lblToday.setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 5));
        panel.add(lblToday, BorderLayout.NORTH);

        if (role.equals("STAFF")) {
            // Staff: view own attendance history
            String sql = "SELECT work_day, status, week_date FROM ATTENDANCE WHERE emp_id=? ORDER BY week_date DESC";
            panel.add(tablePane(runQuery(sql, new String[]{"Weekday Group", "Status Verification", "Calendar Date"}, new Object[]{empId})), BorderLayout.CENTER);

            JButton btnCheckIn = new JButton("Post General Check-In Attendance Entry for " + today);
            btnCheckIn.addActionListener(e -> {
                if (today.equalsIgnoreCase("Saturday") || today.equalsIgnoreCase("Sunday")) {
                    JOptionPane.showMessageDialog(this, "ERP Core Policy: Attendance logging is locked over weekends.");
                } else {
                    executeUpdate("INSERT IGNORE INTO ATTENDANCE (emp_id, work_day, status, week_date) VALUES (?, ?, 'PRESENT', ?)",
                            new Object[]{empId, today, java.sql.Date.valueOf(LocalDate.now())});
                    JOptionPane.showMessageDialog(this, "Daily punch check-in submitted successfully!");
                    refreshCurrentTab();
                }
            });
            panel.add(btnCheckIn, BorderLayout.SOUTH);

        } else {
            // MANAGER / BIG BOSS: view attendance of branch employees with checkboxes
            panel.add(buildAttendanceViewPanel(), BorderLayout.CENTER);
        }

        return panel;
    }

    // Checkbox-based attendance viewer for managers and the Big Boss
    private JPanel buildAttendanceViewPanel() {
        JPanel wrapper = new JPanel(new BorderLayout());

        // Fetch employees for this manager's branch (or all employees for Big Boss)
        String empSQL = role.equals("BIG BOSS")
                ? "SELECT emp_id, first_name, last_name, branch_id FROM NILE_EMPLOYEE ORDER BY branch_id, emp_id"
                : "SELECT emp_id, first_name, last_name, branch_id FROM NILE_EMPLOYEE WHERE branch_id=? ORDER BY emp_id";
        Object[] empParams = role.equals("BIG BOSS") ? new Object[]{} : new Object[]{branch};

        // Determine week dates (Monday–Friday of the current week)
        LocalDate today = LocalDate.now();
        LocalDate monday = today.minusDays(today.getDayOfWeek().getValue() - 1);
        String[] weekDays = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday"};
        LocalDate[] weekDates = new LocalDate[5];
        for (int i = 0; i < 5; i++) weekDates[i] = monday.plusDays(i);

        // Build column headers: Name | Branch | Mon | Tue | Wed | Thu | Fri
        String[] colNames = new String[]{"Employee ID", "Name", "Branch",
                weekDays[0] + "\n" + weekDates[0],
                weekDays[1] + "\n" + weekDates[1],
                weekDays[2] + "\n" + weekDates[2],
                weekDays[3] + "\n" + weekDates[3],
                weekDays[4] + "\n" + weekDates[4]};

        // Custom table model supporting Boolean (checkbox) columns
        DefaultTableModel checkModel = new DefaultTableModel(colNames, 0) {
            @Override
            public Class<?> getColumnClass(int col) {
                return (col >= 3) ? Boolean.class : String.class;
            }
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        // Fetch attendance records for the week
        String attSQL = role.equals("BIG BOSS")
                ? "SELECT emp_id, week_date FROM ATTENDANCE WHERE week_date BETWEEN ? AND ?"
                : "SELECT a.emp_id, a.week_date FROM ATTENDANCE a JOIN NILE_EMPLOYEE e ON a.emp_id=e.emp_id WHERE e.branch_id=? AND a.week_date BETWEEN ? AND ?";

        java.util.Set<String> presentSet = new java.util.HashSet<>();
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps;
            if (role.equals("BIG BOSS")) {
                ps = con.prepareStatement(attSQL);
                ps.setDate(1, java.sql.Date.valueOf(weekDates[0]));
                ps.setDate(2, java.sql.Date.valueOf(weekDates[4]));
            } else {
                ps = con.prepareStatement(attSQL);
                ps.setString(1, branch);
                ps.setDate(2, java.sql.Date.valueOf(weekDates[0]));
                ps.setDate(3, java.sql.Date.valueOf(weekDates[4]));
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                presentSet.add(rs.getString("emp_id") + "_" + rs.getDate("week_date").toLocalDate());
            }
        } catch (Exception ex) { ex.printStackTrace(); }

        // Populate rows
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(empSQL);
            for (int i = 0; i < empParams.length; i++) ps.setObject(i + 1, empParams[i]);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String eid = rs.getString("emp_id");
                String fullName = rs.getString("first_name") + " " + rs.getString("last_name");
                String br = rs.getString("branch_id");
                Object[] row = new Object[8];
                row[0] = eid;
                row[1] = fullName;
                row[2] = br;
                for (int d = 0; d < 5; d++) {
                    row[3 + d] = presentSet.contains(eid + "_" + weekDates[d]);
                }
                checkModel.addRow(row);
            }
        } catch (Exception ex) { ex.printStackTrace(); }

        JTable checkTable = new JTable(checkModel);
        checkTable.setRowHeight(28);
        checkTable.setFillsViewportHeight(true);
        checkTable.getTableHeader().setReorderingAllowed(false);

        // Style the checkbox columns with color indicators
        for (int col = 3; col < 8; col++) {
            final int c = col;
            checkTable.getColumnModel().getColumn(col).setCellRenderer((table, value, isSelected, hasFocus, row, column) -> {
                JCheckBox cb = new JCheckBox();
                cb.setSelected(Boolean.TRUE.equals(value));
                cb.setHorizontalAlignment(SwingConstants.CENTER);
                cb.setBackground(cb.isSelected() ? new Color(212, 237, 218) : new Color(248, 215, 218));
                cb.setOpaque(true);
                return cb;
            });
        }

        JScrollPane sp = new JScrollPane(checkTable);

        JLabel info = new JLabel("Week of " + weekDates[0] + " to " + weekDates[4] + " — Read-only attendance view", SwingConstants.CENTER);
        info.setFont(new Font("Arial", Font.ITALIC, 12));
        info.setForeground(new Color(108, 117, 125));
        info.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));

        wrapper.add(info, BorderLayout.NORTH);
        wrapper.add(sp, BorderLayout.CENTER);
        return wrapper;
    }

    // ── 3. CLIENT RELATIONS COMPONENT ──
    JPanel buildClientPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        String sql = role.equals("BIG BOSS") ? "SELECT * FROM CLIENT" : "SELECT * FROM CLIENT WHERE branch_id=?";
        Object[] p = role.equals("BIG BOSS") ? new Object[]{} : new Object[]{branch};

        panel.add(tablePane(runQuery(sql, new String[]{"Client Account ID", "Full Corporate Entity Name", "Assigned Operational Branch"}, p)), BorderLayout.CENTER);

        JPanel tools = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnAddClient = new JButton("Register New Account");
        btnAddClient.addActionListener(e -> {
            String cid = JOptionPane.showInputDialog("Set Client String Key Identifier ID:");
            String cname = JOptionPane.showInputDialog("Entity Business Trading Name:");
            String br = role.equals("BIG BOSS") ? JOptionPane.showInputDialog("Allocate Anchor Regional Branch:") : branch;
            if (cid != null && cname != null) {
                executeUpdate("INSERT INTO CLIENT VALUES (?, ?, ?)", new Object[]{cid, cname, br});
                refreshCurrentTab();
            }
        });
        tools.add(btnAddClient);
        panel.add(tools, BorderLayout.SOUTH);
        return panel;
    }

    // ── 4. PROCUREMENT LOGISTICS & SUPPLY MATRIX ──
    JPanel buildSupplierPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        String sql = role.equals("BIG BOSS") ? "SELECT * FROM BRANCH_SUPPLIER" : "SELECT * FROM BRANCH_SUPPLIER WHERE branch_id=?";
        Object[] p = role.equals("BIG BOSS") ? new Object[]{} : new Object[]{branch};

        panel.add(tablePane(runQuery(sql, new String[]{"Branch Assignment", "Registered Supplier Profile", "Item Classification Group"}, p)), BorderLayout.CENTER);

        JPanel tools = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnOrder = new JButton("Log Supplier Consignment Invoice Delivery");
        btnOrder.addActionListener(e -> {
            String sup = JOptionPane.showInputDialog("Supplier Business Profile Designation Name:");
            String item = JOptionPane.showInputDialog("Description of Consignment Freight Items:");
            String br = role.equals("BIG BOSS") ? JOptionPane.showInputDialog("Operational Hub Receiving Goods:") : branch;
            if (sup != null && item != null) {
                executeUpdate("INSERT INTO BRANCH_SUPPLIER VALUES (?, ?, ?)", new Object[]{br, sup, item});
                refreshCurrentTab();
            }
        });
        tools.add(btnOrder);
        panel.add(tools, BorderLayout.SOUTH);
        return panel;
    }

    // ── 5. SALES PANEL — UNIVERSAL: All roles can post sales; managers/bigboss also view all branch sales ──
    JPanel buildSalesPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        // View: managers and big boss see full branch/company sales history from WORKS_WITH + SALES_LOG
        JTabbedPane salesTabs = new JTabbedPane();

        // Sub-tab 1: WORKS_WITH aggregate totals (existing logic preserved)
        String aggSQL = role.equals("BIG BOSS")
                ? "SELECT w.emp_id, e.first_name, w.client_id, w.total_sales FROM WORKS_WITH w JOIN NILE_EMPLOYEE e ON w.emp_id=e.emp_id"
                : "SELECT w.emp_id, e.first_name, w.client_id, w.total_sales FROM WORKS_WITH w JOIN NILE_EMPLOYEE e ON w.emp_id=e.emp_id WHERE e.branch_id=?";
        Object[] aggP = role.equals("BIG BOSS") ? new Object[]{} : new Object[]{branch};
        salesTabs.addTab("Aggregate Sales Totals",
                tablePane(runQuery(aggSQL, new String[]{"Sales Staff ID", "Employee Agent First Name", "Target Client Account ID", "Aggregated Gross Sales Volume (UGX)"}, aggP)));

        // Sub-tab 2: Detailed sales log (from new SALES_LOG table)
        String logSQL = role.equals("BIG BOSS")
                ? "SELECT sl.id, sl.emp_id, CONCAT(e.first_name,' ',e.last_name) AS name, sl.client_id, sl.amount, sl.branch_id, sl.sale_date FROM SALES_LOG sl JOIN NILE_EMPLOYEE e ON sl.emp_id=e.emp_id ORDER BY sl.sale_date DESC"
                : role.equals("STAFF")
                    ? "SELECT sl.id, sl.emp_id, CONCAT(e.first_name,' ',e.last_name) AS name, sl.client_id, sl.amount, sl.branch_id, sl.sale_date FROM SALES_LOG sl JOIN NILE_EMPLOYEE e ON sl.emp_id=e.emp_id WHERE sl.emp_id=? ORDER BY sl.sale_date DESC"
                    : "SELECT sl.id, sl.emp_id, CONCAT(e.first_name,' ',e.last_name) AS name, sl.client_id, sl.amount, sl.branch_id, sl.sale_date FROM SALES_LOG sl JOIN NILE_EMPLOYEE e ON sl.emp_id=e.emp_id WHERE sl.branch_id=? ORDER BY sl.sale_date DESC";
        Object[] logP = role.equals("BIG BOSS") ? new Object[]{} : new Object[]{branch.equals(branch) && role.equals("STAFF") ? empId : branch};
        salesTabs.addTab("Sales Transaction Log",
                tablePane(runQuery(logSQL, new String[]{"Log #", "Emp ID", "Employee Name", "Client ID", "Amount (UGX)", "Branch", "Date"}, logP)));

        panel.add(salesTabs, BorderLayout.CENTER);

        // Bottom toolbar: ALL roles can post a sale
        JPanel tools = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tools.setBorder(BorderFactory.createTitledBorder("Post New Sale"));

        JButton btnSale = new JButton("Record My Sale");
        btnSale.setBackground(new Color(39, 174, 96));
        btnSale.setForeground(Color.WHITE);
        btnSale.addActionListener(e -> {
            String cId = JOptionPane.showInputDialog("Enter Valid Client ID Target Link:");
            String amountStr = JOptionPane.showInputDialog("Transaction Net Contract Worth Amount (UGX):");
            if (cId == null || amountStr == null || cId.trim().isEmpty() || amountStr.trim().isEmpty()) return;

            long amount;
            try {
                amount = Long.parseLong(amountStr.trim());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid amount entered. Please enter a numeric value.");
                return;
            }

            // 1. Update WORKS_WITH aggregate (existing logic preserved)
            executeUpdate("INSERT INTO WORKS_WITH (emp_id, client_id, total_sales) VALUES (?, ?, ?) " +
                          "ON DUPLICATE KEY UPDATE total_sales = total_sales + ?",
                    new Object[]{empId, cId, amount, amount});

            // 2. Log the individual sale in SALES_LOG
            executeUpdate("INSERT INTO SALES_LOG (emp_id, client_id, amount, branch_id) VALUES (?, ?, ?, ?)",
                    new Object[]{empId, cId, amount, branch});

            // 3. Credit the branch treasury with the sale amount
            executeUpdate("UPDATE BRANCH_BUDGET SET balance = balance + ? WHERE branch_id=?",
                    new Object[]{amount, branch});

            // 4. Log the treasury credit in FINANCE_LOG
            executeUpdate("INSERT INTO FINANCE_LOG (payee_id, amount, type, paid_by, branch_id) VALUES (?,?,?,?,?)",
                    new Object[]{"SALES_REVENUE_" + cId, (int) amount, "SALES_CREDIT", empId, branch});

            // 5. Notify branch manager(s) about this sale
            String notifMsg = "SALE ALERT: Employee " + empId + " (" + name + ") posted a sale of " +
                              amount + " UGX from client " + cId + " on " + LocalDate.now() + ".";
            executeUpdate("INSERT INTO NOTIFICATIONS (emp_id, message) " +
                          "SELECT emp_id, ? FROM NILE_EMPLOYEE WHERE branch_id=? AND role IN ('MANAGER','BIG BOSS')",
                    new Object[]{notifMsg, branch});

            JOptionPane.showMessageDialog(this, "Sale recorded! Branch treasury has been credited " + amount + " UGX.\nManager has been notified.");
            refreshCurrentTab();
        });
        tools.add(btnSale);

        // Summary label showing employee's own total sales
        long myTotal = getScalarValue("SELECT COALESCE(SUM(total_sales),0) FROM WORKS_WITH WHERE emp_id='" + empId + "'");
        JLabel lblMyTotal = new JLabel("  |  Your Total Sales: " + myTotal + " UGX");
        lblMyTotal.setFont(new Font("Arial", Font.BOLD, 13));
        lblMyTotal.setForeground(new Color(39, 174, 96));
        tools.add(lblMyTotal);

        panel.add(tools, BorderLayout.SOUTH);
        return panel;
    }

    // ── 6. FINANCIAL TREASURY AND REGIONAL BANKING ENGINE ──
    JPanel buildFinancePanel() {
        JPanel panel = new JPanel(new BorderLayout());

        long currentBalance = getScalarValue("SELECT balance FROM BRANCH_BUDGET WHERE branch_id='" + branch + "'");
        JLabel lblBudget = new JLabel("Available Regional Operational Reserve Balance: " + currentBalance + " UGX", SwingConstants.CENTER);
        lblBudget.setFont(new Font("Arial", Font.BOLD, 18));
        lblBudget.setForeground(new Color(46, 204, 113));
        lblBudget.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));
        panel.add(lblBudget, BorderLayout.NORTH);

        String sql = role.equals("BIG BOSS") ? "SELECT * FROM FINANCE_LOG" : "SELECT * FROM FINANCE_LOG WHERE branch_id=?";
        Object[] p = role.equals("BIG BOSS") ? new Object[]{} : new Object[]{branch};
        panel.add(tablePane(runQuery(sql, new String[]{"Log Ref #", "Beneficiary/Entity Account", "Disbursement Total", "Payment Profile Mode", "Authorized By Key", "Regional Branch Root", "Processing Date/Time Stamp"}, p)), BorderLayout.CENTER);

        JPanel tools = new JPanel();
        if (role.equals("MANAGER")) {
            JButton btnPayStaff = new JButton("Run Staff Branch Payroll");
            btnPayStaff.addActionListener(e -> processDisbursement("STAFF", "REGIONAL_SALARY"));

            JButton btnPaySup = new JButton("Clear Open Vendor Supplier Invoices");
            btnPaySup.addActionListener(e -> processDisbursement(null, "VENDOR_PAYMENT"));

            tools.add(btnPayStaff);
            tools.add(btnPaySup);
        }

        if (role.equals("BIG BOSS")) {
            JButton btnPayManagers = new JButton("Authorize National Management Compensation Package");
            btnPayManagers.addActionListener(e -> processDisbursement("MANAGER", "MANAGEMENT_COMPENSATION"));
            tools.add(btnPayManagers);
        }

        panel.add(tools, BorderLayout.SOUTH);
        return panel;
    }

    private void processDisbursement(String targetRole, String paymentType) {
        String calculationSQL;
        if (paymentType.equals("REGIONAL_SALARY")) {
            calculationSQL = "SELECT SUM(salary) FROM NILE_EMPLOYEE WHERE branch_id='" + branch + "' AND role='" + targetRole + "'";
        } else if (paymentType.equals("MANAGEMENT_COMPENSATION")) {
            calculationSQL = "SELECT SUM(salary) FROM NILE_EMPLOYEE WHERE role='MANAGER'";
        } else {
            String amt = JOptionPane.showInputDialog("Enter Gross Sum Valuation to wire to external Supplier Account:");
            if (amt != null) executeCorporateDeduction("EXTERNAL_VENDOR_ENTITY", Integer.parseInt(amt), "SUPPLIER_LOGISTICS_PMT");
            return;
        }

        long aggregatePayableAmount = getScalarValue(calculationSQL);
        int confirmationState = JOptionPane.showConfirmDialog(this, "Verify total corporate liquidity transfer valuation: " + aggregatePayableAmount + " UGX. Commit to master blockchain database ledger?");
        if (confirmationState == JOptionPane.OK_OPTION) {
            executeCorporateDeduction("REGIONAL_GROUP_DISBURSEMENT", (int) aggregatePayableAmount, paymentType);
        }
    }

    private void executeCorporateDeduction(String destinationAccountKey, int totalDisbursedValue, String disbursementClassification) {
        executeUpdate("UPDATE BRANCH_BUDGET SET balance = balance - ? WHERE branch_id=?", new Object[]{totalDisbursedValue, branch});
        executeUpdate("INSERT INTO FINANCE_LOG (payee_id, amount, type, paid_by, branch_id) VALUES (?,?,?,?,?)",
                new Object[]{destinationAccountKey, totalDisbursedValue, disbursementClassification, empId, branch});

        if (disbursementClassification.equals("REGIONAL_SALARY")) {
            String msg = "System Notice: Monthly payroll salary credits for your branch matching " + LocalDate.now().getMonth() + " have processed.";
            executeUpdate("INSERT INTO NOTIFICATIONS (emp_id, message) SELECT emp_id, ? FROM NILE_EMPLOYEE WHERE branch_id=? AND role='STAFF'", new Object[]{msg, branch});
        }

        JOptionPane.showMessageDialog(this, "Financial transaction authorized. Master treasury data synchronized.");
        refreshCurrentTab();
    }

    // ── REUSABLE CORE FRAMEWORK SYSTEM UTILITIES ──
    private void showNotifications() {
        String sql = "SELECT message, created_at FROM NOTIFICATIONS WHERE emp_id=? ORDER BY created_at DESC";
        DefaultTableModel model = runQuery(sql, new String[]{"Notification Message Core Description", "System Generation Time Stamp"}, new Object[]{empId});
        JOptionPane.showMessageDialog(this, new JScrollPane(new JTable(model)), "System Notifications Panel Center", JOptionPane.INFORMATION_MESSAGE);
        executeUpdate("UPDATE NOTIFICATIONS SET is_read=TRUE WHERE emp_id=?", new Object[]{empId});
    }

    private JPanel createEntryPanel(String workspaceIdStringKey, String localizedInterfaceTitle) {
        JPanel parentWrapperPanel = new JPanel(new BorderLayout());
        parentWrapperPanel.putClientProperty("WorkspaceIDKey", workspaceIdStringKey);

        JPanel backgroundGatekeeperLandingPanel = new JPanel(new GridBagLayout());
        JButton interactionTriggerButton = new JButton("Open " + localizedInterfaceTitle);
        interactionTriggerButton.setPreferredSize(new Dimension(360, 60));

        interactionTriggerButton.addActionListener(e -> {
            parentWrapperPanel.removeAll();
            parentWrapperPanel.setLayout(new BorderLayout());

            if (workspaceIdStringKey.equals("EMPLOYEES")) parentWrapperPanel.add(buildEmployeePanel(), BorderLayout.CENTER);
            else if (workspaceIdStringKey.equals("ATTENDANCE")) parentWrapperPanel.add(buildAttendancePanel(), BorderLayout.CENTER);
            else if (workspaceIdStringKey.equals("CLIENTS")) parentWrapperPanel.add(buildClientPanel(), BorderLayout.CENTER);
            else if (workspaceIdStringKey.equals("SUPPLIERS")) parentWrapperPanel.add(buildSupplierPanel(), BorderLayout.CENTER);
            else if (workspaceIdStringKey.equals("SALES")) parentWrapperPanel.add(buildSalesPanel(), BorderLayout.CENTER);
            else if (workspaceIdStringKey.equals("FINANCE")) parentWrapperPanel.add(buildFinancePanel(), BorderLayout.CENTER);

            parentWrapperPanel.revalidate();
            parentWrapperPanel.repaint();
        });

        backgroundGatekeeperLandingPanel.add(interactionTriggerButton);
        parentWrapperPanel.add(backgroundGatekeeperLandingPanel, BorderLayout.CENTER);
        return parentWrapperPanel;
    }

    void refreshCurrentTab() {
        if (tabs == null) return;
        int activeTabViewportIndex = tabs.getSelectedIndex();
        if (activeTabViewportIndex == -1) return;

        JPanel focusedContainerWorkspacePanel = (JPanel) tabs.getComponentAt(activeTabViewportIndex);
        String metadataPanelIdentityTokenTag = (String) focusedContainerWorkspacePanel.getClientProperty("WorkspaceIDKey");

        if (metadataPanelIdentityTokenTag != null && focusedContainerWorkspacePanel.getComponentCount() > 0) {
            Component primaryActiveInterfaceNode = focusedContainerWorkspacePanel.getComponent(0);
            if (primaryActiveInterfaceNode instanceof JPanel && ((JPanel) primaryActiveInterfaceNode).getLayout() instanceof GridBagLayout) {
                return; // Gatekeeper screen is active; postpone automatic database streaming sync updates
            }

            focusedContainerWorkspacePanel.removeAll();
            if (metadataPanelIdentityTokenTag.equals("EMPLOYEES")) focusedContainerWorkspacePanel.add(buildEmployeePanel(), BorderLayout.CENTER);
            else if (metadataPanelIdentityTokenTag.equals("ATTENDANCE")) focusedContainerWorkspacePanel.add(buildAttendancePanel(), BorderLayout.CENTER);
            else if (metadataPanelIdentityTokenTag.equals("CLIENTS")) focusedContainerWorkspacePanel.add(buildClientPanel(), BorderLayout.CENTER);
            else if (metadataPanelIdentityTokenTag.equals("SUPPLIERS")) focusedContainerWorkspacePanel.add(buildSupplierPanel(), BorderLayout.CENTER);
            else if (metadataPanelIdentityTokenTag.equals("SALES")) focusedContainerWorkspacePanel.add(buildSalesPanel(), BorderLayout.CENTER);
            else if (metadataPanelIdentityTokenTag.equals("FINANCE")) focusedContainerWorkspacePanel.add(buildFinancePanel(), BorderLayout.CENTER);

            focusedContainerWorkspacePanel.revalidate();
            focusedContainerWorkspacePanel.repaint();
        }
    }

    private long getScalarValue(String sqlStatementTarget) {
        try (Connection dbConnectionLinkReference = DBConnection.getConnection();
             Statement masterExecutionPipelineStatement = dbConnectionLinkReference.createStatement();
             ResultSet databaseResultCursorInstance = masterExecutionPipelineStatement.executeQuery(sqlStatementTarget)) {
            if (databaseResultCursorInstance.next()) return databaseResultCursorInstance.getLong(1);
        } catch (Exception runtimeErrorDiagnostics) { runtimeErrorDiagnostics.printStackTrace(); }
        return 0;
    }

    private void executeUpdate(String sqlConstructQuery, Object[] inputBoundParametersArray) {
        try (Connection conLinkReference = DBConnection.getConnection();
             PreparedStatement preparedStatementSQLHandle = conLinkReference.prepareStatement(sqlConstructQuery)) {
            for (int parameterIndexIterator = 0; parameterIndexIterator < inputBoundParametersArray.length; parameterIndexIterator++) {
                preparedStatementSQLHandle.setObject(parameterIndexIterator + 1, inputBoundParametersArray[parameterIndexIterator]);
            }
            preparedStatementSQLHandle.executeUpdate();
        } catch (Exception executionFailureTrace) { executionFailureTrace.printStackTrace(); }
    }

    private DefaultTableModel runQuery(String targetSqlQuery, String[] visualColumnLabelsArray, Object[] analyticalParametersArray) {
        DefaultTableModel functionalUIDataGridModel = new DefaultTableModel(visualColumnLabelsArray, 0);
        try (Connection connectionCoreBridgeReference = DBConnection.getConnection();
             PreparedStatement operationalPreparedStatementQueryHandle = connectionCoreBridgeReference.prepareStatement(targetSqlQuery)) {
            for (int parameterIndexLoop = 0; parameterIndexLoop < analyticalParametersArray.length; parameterIndexLoop++) {
                operationalPreparedStatementQueryHandle.setObject(parameterIndexLoop + 1, analyticalParametersArray[parameterIndexLoop]);
            }
            try (ResultSet matchingQueryResultSetCursor = operationalPreparedStatementQueryHandle.executeQuery()) {
                while (matchingQueryResultSetCursor.next()) {
                    Object[] singleRowContentBuffer = new Object[visualColumnLabelsArray.length];
                    for (int gridColumnCursor = 0; gridColumnCursor < visualColumnLabelsArray.length; gridColumnCursor++) {
                        singleRowContentBuffer[gridColumnCursor] = matchingQueryResultSetCursor.getObject(gridColumnCursor + 1);
                    }
                    functionalUIDataGridModel.addRow(singleRowContentBuffer);
                }
            }
        } catch (Exception structuralQueryErrorTrace) { structuralQueryErrorTrace.printStackTrace(); }
        return functionalUIDataGridModel;
    }

    private void showAddEmployeeDialog() {
        JTextField id = new JTextField(); JTextField fn = new JTextField();
        JTextField ln = new JTextField(); JTextField br = new JTextField();
        JTextField rl = new JTextField("STAFF"); JTextField sl = new JTextField();
        Object[] fields = {"Employee Custom ID String Label:", id, "Legal First Name:", fn, "Legal Last Name:", ln, "Corporate Office Branch Tag Assignment:", br, "Enterprise Access Control Role Level:", rl, "Agreed Initial Compensation Salary Base (UGX):", sl};
        if (JOptionPane.showConfirmDialog(null, fields, "Enterprise Human Resources Integration Portal", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            executeUpdate("INSERT INTO NILE_EMPLOYEE (emp_id, first_name, last_name, branch_id, role, salary, password) VALUES (?,?,?,?,?,?,?)",
                    new Object[]{id.getText(), fn.getText(), ln.getText(), br.getText(), rl.getText(), sl.getText(), id.getText()});
            refreshCurrentTab();
        }
    }

    private JScrollPane tablePane(DefaultTableModel modelInstanceArgument) {
        JTable frameworkVisualGridTableComponent = new JTable(modelInstanceArgument);
        frameworkVisualGridTableComponent.setRowHeight(26);
        frameworkVisualGridTableComponent.setFillsViewportHeight(true);
        return new JScrollPane(frameworkVisualGridTableComponent);
    }
}
