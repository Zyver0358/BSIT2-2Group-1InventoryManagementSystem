/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ds.trys;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import ds.trys.InventoryManager.InventoryException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author Rodnie Lastimoso
 */
public class UserFrame extends JFrame implements ActionListener {
    private final InventoryManager manager;
    private ArrayList<String[]> shownUsers = new ArrayList<>();

    private DefaultTableModel userModel;
    private JTable userTable;
    private JScrollPane userScroll;
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JLabel lbUsername, lbPassword, lbNote;
    private JButton btnAddStaff, btnUpdatePass, btnDeleteStaff, btnRefreshUser;

    public UserFrame(InventoryManager manager) {
        this.manager = manager;
        setTitle("Manage User Accounts [Admin Only]");
        setSize(650, 400);
        setLayout(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        initTable();
        initForm();
        initButtons();
        refreshTable();
    }

    private void initTable() {
        userModel = new DefaultTableModel(new String[]{"Username", "Role"}, 0);
        userTable = new JTable(userModel);
        userTable.setDefaultEditor(Object.class, null);
        userTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        userScroll = new JScrollPane(userTable);
        userScroll.setBounds(10, 10, 615, 200);
        add(userScroll);

    }

    private void initForm() {
        lbUsername = new JLabel("Username:");
        lbUsername.setBounds(10, 225, 80, 30);
        add(lbUsername);
        txtUsername = new JTextField();
        txtUsername.setBounds(90, 225, 200, 30);
        add(txtUsername);

        lbPassword = new JLabel("Password:");
        lbPassword.setBounds(310, 225, 80, 30);
        add(lbPassword);
        txtPassword = new JPasswordField();
        txtPassword.setBounds(390, 225, 200, 30);
        add(txtPassword);

        lbNote = new JLabel("New accounts get the Inventory Staff role. Select a row to change/delete.");
        lbNote.setBounds(10, 262, 600, 20);
        add(lbNote);
    }

    private void initButtons() {
        btnAddStaff = new JButton("Add Staff");
        btnAddStaff.setBounds(10, 295, 130, 30);
        add(btnAddStaff);

        btnUpdatePass = new JButton("Change Password");
        btnUpdatePass.setBounds(150, 295, 150, 30);
        add(btnUpdatePass);

        btnDeleteStaff = new JButton("Delete Staff");
        btnDeleteStaff.setBounds(310, 295, 130, 30);
        add(btnDeleteStaff);

        btnRefreshUser = new JButton("Refresh");
        btnRefreshUser.setBounds(450, 295, 100, 30);
        add(btnRefreshUser);

        btnAddStaff.addActionListener(this);
        btnUpdatePass.addActionListener(this);
        btnDeleteStaff.addActionListener(this);
        btnRefreshUser.addActionListener(this);
    }

    // ---------- display ----------

    private void refreshTable() {
        try {
            shownUsers = manager.getUsers();
            userModel.setRowCount(0);
            for (String[] u : shownUsers) { // {username, role}
                userModel.addRow(new Object[]{u[0], InventoryManager.roleLabel(u[1])});
            }
        } catch (InventoryException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearForm() {
        txtUsername.setText("");
        txtPassword.setText("");
        userTable.clearSelection();
    }

    private String password() {
        return new String(txtPassword.getPassword()).trim();
    }

    /** @return the selected Staff user, or null (a message is shown) if none or if it is the Admin. */
    private String selectedStaff() {
        int row = userTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a staff account from the table first.", "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }
        String[] user = shownUsers.get(row);
        if (DBConnection.ROLE_ADMIN.equalsIgnoreCase(user[1])) {
            JOptionPane.showMessageDialog(this, "The Admin account cannot be changed or deleted here.", "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }
        return user[0];
    }

    // ---------- actions ----------

    private void addStaff() {
        try {
            manager.addStaff(txtUsername.getText().trim(), password());
            clearForm();
            refreshTable();
            JOptionPane.showMessageDialog(this, "Inventory Staff account created successfully!");
        } catch (InventoryException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void changePassword() {
        String staff = selectedStaff();
        if (staff == null) return;
        try {
            boolean updated = manager.changeStaffPassword(staff, password());
            if (updated) {
                clearForm();
                JOptionPane.showMessageDialog(this, "Password updated successfully!");
            } else {
                refreshTable();
                JOptionPane.showMessageDialog(this, "Account no longer exists.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (InventoryException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteStaff() {
        String staff = selectedStaff();
        if (staff == null) return;
        if (JOptionPane.showConfirmDialog(this, "Delete the selected staff account?", "Please Confirm", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            manager.deleteStaff(staff);
            clearForm();
            refreshTable();
            JOptionPane.showMessageDialog(this, "Staff account deleted from the database.");
        } catch (InventoryException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnAddStaff) {
            addStaff();
        } else if (e.getSource() == btnUpdatePass) {
            changePassword();
        } else if (e.getSource() == btnDeleteStaff) {
            deleteStaff();
        } else if (e.getSource() == btnRefreshUser) {
            refreshTable();
        }
    }
}
