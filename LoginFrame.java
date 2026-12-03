package hospitalsystem;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javax.swing.*;

public class LoginFrame extends JFrame {
    private JTextField userField;
    private JPasswordField passField;
    private JButton loginButton;
    private JButton exitButton;

    public LoginFrame() {
        super("Hospital Management System - Login");
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(242, 248, 252));

        JLabel titleLabel = new JLabel("City Care Hospital Login", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        titleLabel.setForeground(new Color(0, 105, 130));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(12, 10, 0, 10));
        add(titleLabel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        centerPanel.setBackground(new Color(242, 248, 252));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 30));

        JLabel userLabel = new JLabel("Username:");
        userLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        userField = new JTextField(15);

        JLabel passLabel = new JLabel("Password:");
        passLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        passField = new JPasswordField(15);

        centerPanel.add(userLabel);
        centerPanel.add(userField);
        centerPanel.add(passLabel);
        centerPanel.add(passField);
        add(centerPanel, BorderLayout.CENTER);

        JPanel southPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        southPanel.setBackground(new Color(242, 248, 252));
        loginButton = new JButton("Login");
        exitButton = new JButton("Exit");
        southPanel.add(loginButton);
        southPanel.add(exitButton);
        add(southPanel, BorderLayout.SOUTH);

        LoginHandler handler = new LoginHandler();
        loginButton.addActionListener(handler);
        passField.addActionListener(handler);
        exitButton.addActionListener(handler);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 225);
        setLocationRelativeTo(null);
    }

    private class LoginHandler implements ActionListener {
        public void actionPerformed(ActionEvent event) {
            if (event.getSource() == exitButton) {
                System.exit(0);
            } else if (event.getSource() == loginButton || event.getSource() == passField) {
                String enteredUser = userField.getText().trim();
                String enteredPass = new String(passField.getPassword()).trim();

                if (enteredUser.isEmpty() || enteredPass.isEmpty()) {
                    JOptionPane.showMessageDialog(LoginFrame.this, "Enter username and password", "Warning", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                String url = "jdbc:mysql://localhost:3306/hospital_db";
                String dbUser = "root";
                String dbPass = "";
                String query = "SELECT * FROM users WHERE username = '" + enteredUser + "' AND password = '" + enteredPass + "'";

                Connection connection = null;
                Statement statement = null;
                ResultSet resultSet = null;

                try {
                    connection = DriverManager.getConnection(url, dbUser, dbPass);
                    statement = connection.createStatement();
                    resultSet = statement.executeQuery(query);

                    if (resultSet.next()) {
                        String role = resultSet.getString("role");
                        JOptionPane.showMessageDialog(LoginFrame.this, "Welcome " + enteredUser + " (" + role + ")");
                        MainHospitalFrame mainFrame = new MainHospitalFrame(enteredUser, role);
                        mainFrame.setVisible(true);
                        dispose();
                    } else {
                        JOptionPane.showMessageDialog(LoginFrame.this, "Wrong username or password", "Login Failed", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(LoginFrame.this, ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
                } finally {
                    try {
                        if (resultSet != null) resultSet.close();
                        if (statement != null) statement.close();
                        if (connection != null) connection.close();
                    } catch (SQLException ex) {
                        ex.printStackTrace();
                    }
                }
            }
        }
    }
}
