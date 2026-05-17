import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class LoginForm extends JFrame {

    JTextField txtId;
    JPasswordField txtPassword;
    JButton btnLogin;

    // DEV CREDENTIALS FOR BIGB0SS(EMP-001) 
    private static final String DEV_ID  = "EMP-001";
    private static final String DEV_PWD = "EMP-001";
  
    public LoginForm() {
        setTitle("Nile Logistics Uganda – Login  [DEV MODE]");
        setSize(320, 280);
        setLayout(null);
        setLocationRelativeTo(null);

        JLabel lblTitle = new JLabel("Nile Logistics Uganda", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 14));
        lblTitle.setBounds(10, 10, 290, 25);
        add(lblTitle);

        JLabel lblId = new JLabel("Employee ID:");
        lblId.setBounds(20, 50, 100, 25);
        add(lblId);

        txtId = new JTextField(DEV_ID);
        txtId.setBounds(130, 50, 150, 25);
        add(txtId);

        JLabel lblPwd = new JLabel("Password:");
        lblPwd.setBounds(20, 90, 100, 25);
        add(lblPwd);

        txtPassword = new JPasswordField();
        txtPassword.setText(DEV_PWD);
        txtPassword.setBounds(130, 90, 150, 25);
        add(txtPassword);

        btnLogin = new JButton("Login");
        btnLogin.setBounds(105, 135, 100, 30);
        add(btnLogin);

        btnLogin.addActionListener(e -> login());
        txtPassword.addActionListener(e -> login());

        // DEV hint panel 
        JPanel devPanel = new JPanel(null);
        devPanel.setBounds(10, 180, 290, 60);
        devPanel.setBackground(new Color(255, 243, 205));
        devPanel.setBorder(BorderFactory.createLineBorder(new Color(255, 193, 7), 1));

        JLabel devTitle = new JLabel("🤓 DEV MODE Default Credentials", SwingConstants.CENTER);
        devTitle.setFont(new Font("Arial", Font.BOLD, 10));
        devTitle.setForeground(new Color(130, 80, 0));
        devTitle.setBounds(0, 4, 290, 16);
        devPanel.add(devTitle);

        JLabel devCreds = new JLabel("Emp ID: " + DEV_ID + "   |   Password: " + DEV_PWD, SwingConstants.CENTER);
        devCreds.setFont(new Font("Monospaced", Font.BOLD, 11));
        devCreds.setForeground(new Color(100, 50, 0));
        devCreds.setBounds(0, 24, 290, 16);
        devPanel.add(devCreds);

        JLabel devNote = new JLabel("(Fields pre-filled – just click Login)", SwingConstants.CENTER);
        devNote.setFont(new Font("Arial", Font.ITALIC, 9));
        devNote.setForeground(new Color(150, 100, 0));
        devNote.setBounds(0, 42, 290, 14);
        devPanel.add(devNote);

        add(devPanel);
      

        // EXIT_ON_CLOSE only when the login window itself is closed (not on logout)
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setVisible(true);
    }

    void login() {
        String id  = txtId.getText().trim();
        String pwd = new String(txtPassword.getPassword()).trim();

        if (id.isEmpty() || pwd.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.");
            return;
        }

        try {
            Connection con = DBConnection.getConnection();
            if (con == null) {
                JOptionPane.showMessageDialog(this, "Database connection failed.");
                return;
            }

            String sql = "SELECT * FROM NILE_EMPLOYEE WHERE emp_id=? AND password=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, id);
            ps.setString(2, pwd);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String role   = rs.getString("role");
                String branch = rs.getString("branch_id");
                String name   = rs.getString("first_name") + " " + rs.getString("last_name");

                JOptionPane.showMessageDialog(this, "Welcome, " + name + "!");

                // Hide the login form instead of disposing it
                setVisible(false);

                // Pass 'this' so Dashboard can show it again on logout
                new Dashboard(id, name, role, branch, this);

            } else {
                JOptionPane.showMessageDialog(this, "Invalid Employee ID or Password.");
            }

            con.close();
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }
}
