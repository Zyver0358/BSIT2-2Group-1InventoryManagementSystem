/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ds.trys;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import ds.trys.InventoryManager.InventoryException;
import javax.swing.*;

/**
 *
 */
public class LoginFrame extends JFrame implements ActionListener {
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private JLabel lbUser, lbPass, lbTitle;

    public LoginFrame() {
        setTitle("Login - Inventory System");
        setSize(350, 250);
        setLayout(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        lbTitle = new JLabel("System Login");
        lbTitle.setFont(lbTitle.getFont().deriveFont(java.awt.Font.BOLD, 16f));
        lbTitle.setBounds(110, 20, 150, 30);
        add(lbTitle);

        lbUser = new JLabel("Username:");
        lbUser.setBounds(30, 70, 80, 25);
        add(lbUser);

        txtUsername = new JTextField();
        txtUsername.setBounds(110, 70, 180, 25);
        add(txtUsername);

        lbPass = new JLabel("Password:");
        lbPass.setBounds(30, 110, 80, 25);
        add(lbPass);

        txtPassword = new JPasswordField();
        txtPassword.setBounds(110, 110, 180, 25);
        add(txtPassword);

        btnLogin = new JButton("Login");
        btnLogin.setBounds(120, 160, 100, 30);
        add(btnLogin);

        btnLogin.addActionListener(this);
        txtPassword.addActionListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();
        try {
            String[] user = InventoryManager.login(username, password); // {username, role}
            dispose();
            new DashboardFrame(user[1], user[0]).setVisible(true);
        } catch (InventoryException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            txtPassword.setText("");
        }
    }
}
Displaying LoginFrame.java.
