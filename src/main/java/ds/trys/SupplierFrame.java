/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ds.trys;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import ds.trys.InventoryManager.InventoryException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author Rudy Anonuevo
 */
public class SupplierFrame extends JFrame implements ActionListener {
    private final InventoryManager manager;

    private DefaultTableModel supplierModel;
    private JTable supplierTable;
    private JScrollPane supplierScroll;
    private JTextField txtSID, txtName, txtContact;
    private JLabel lbSupSID, lbSupName, lbSupContact;
    private JButton btnAddSupplier, btnUpdateSupplier, btnDeleteSupplier, btnRefreshSupplier, btnLoadSupplier;

    public SupplierFrame(InventoryManager manager) {
        this.manager = manager;
        setTitle(manager.isAdmin() ? "Manage Suppliers" : "View Suppliers [Staff - View Only]");
        setSize(650, 420);
        setLayout(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        initTable();
        initForm();
        initButtons();
        applyRolePermissions();
        refreshTable();
    }

    private void initTable() {
        String[] columns = {"Supplier ID", "Supplier Name", "Contact Info"};
        supplierModel = new DefaultTableModel(columns, 0);
        supplierTable = new JTable(supplierModel);
        supplierTable.setDefaultEditor(Object.class, null);
        supplierTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        supplierScroll = new JScrollPane(supplierTable);
        supplierScroll.setBounds(10, 10, 615, 200);
        add(supplierScroll);

    }

    private void initForm() {
        lbSupSID = new JLabel("Supplier ID:");
        lbSupSID.setBounds(10, 225, 80, 30);
        add(lbSupSID);
        txtSID = new JTextField();
        txtSID.setBounds(90, 225, 100, 30);
        add(txtSID);

        lbSupName = new JLabel("Name:");
        lbSupName.setBounds(205, 225, 45, 30);
        add(lbSupName);
        txtName = new JTextField();
        txtName.setBounds(250, 225, 150, 30);
        add(txtName);

        lbSupContact = new JLabel("Contact:");
        lbSupContact.setBounds(415, 225, 60, 30);
        add(lbSupContact);
        txtContact = new JTextField();
        txtContact.setBounds(475, 225, 150, 30);
        add(txtContact);
    }

    private void initButtons() {
        btnAddSupplier = new JButton("Add Supplier");
        btnAddSupplier.setBounds(10, 280, 130, 30);
        add(btnAddSupplier);

        btnUpdateSupplier = new JButton("Update Supplier");
        btnUpdateSupplier.setBounds(150, 280, 140, 30);
        add(btnUpdateSupplier);

        btnDeleteSupplier = new JButton("Delete Supplier");
        btnDeleteSupplier.setBounds(300, 280, 140, 30);
        add(btnDeleteSupplier);

        btnRefreshSupplier = new JButton("Refresh");
        btnRefreshSupplier.setBounds(450, 280, 100, 30);
        add(btnRefreshSupplier);

        btnLoadSupplier = new JButton("Load Selected Row");
        btnLoadSupplier.setBounds(10, 320, 180, 30);
        add(btnLoadSupplier);

        btnAddSupplier.addActionListener(this);
        btnUpdateSupplier.addActionListener(this);
        btnDeleteSupplier.addActionListener(this);
        btnRefreshSupplier.addActionListener(this);
        btnLoadSupplier.addActionListener(this);
    }

    private void applyRolePermissions() {
        if (!manager.isAdmin()) {
            btnAddSupplier.setEnabled(false);
            btnUpdateSupplier.setEnabled(false);
            btnDeleteSupplier.setEnabled(false);
            txtSID.setEditable(false);
            txtName.setEditable(false);
            txtContact.setEditable(false);
        }
    }

    // ---------- display ----------

    private void refreshTable() {
        try {
            manager.loadData();
            showSuppliers();
        } catch (InventoryException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showSuppliers() {
        supplierModel.setRowCount(0);
        for (Supplier s : manager.getSuppliers()) {
            supplierModel.addRow(new Object[]{s.getId(), s.getName(), s.getContactInfo()});
        }
    }

    private void loadSelectedRow() {
        int row = supplierTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a supplier from the table first.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        txtSID.setText(supplierModel.getValueAt(row, 0).toString());
        txtName.setText(supplierModel.getValueAt(row, 1).toString());
        txtContact.setText(supplierModel.getValueAt(row, 2).toString());
    }

    private void clearForm() {
        txtSID.setText("");
        txtName.setText("");
        txtContact.setText("");
        supplierTable.clearSelection();
    }

    // ---------- actions ----------

    private void addSupplier() {
        try {
            manager.addSupplier(new Supplier(txtSID.getText().trim(), txtName.getText().trim(), txtContact.getText().trim()));
            showSuppliers();
            clearForm();
            JOptionPane.showMessageDialog(this, "Supplier added to the database successfully!");
        } catch (InventoryException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateSupplier() {
        int row = supplierTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a supplier from the table first.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String id = supplierModel.getValueAt(row, 0).toString();
        try {
            boolean updated = manager.updateSupplier(id, txtName.getText().trim(), txtContact.getText().trim());
            showSuppliers();
            if (updated) {
                clearForm();
                JOptionPane.showMessageDialog(this, "Supplier updated in the database successfully!");
            } else {
                JOptionPane.showMessageDialog(this, "Supplier no longer exists.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (InventoryException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSupplier() {
        int row = supplierTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a supplier from the table first.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Delete the selected supplier?", "Please Confirm", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            manager.deleteSupplier(supplierModel.getValueAt(row, 0).toString());
            showSuppliers();
            clearForm();
            JOptionPane.showMessageDialog(this, "Supplier deleted from the database successfully!");
        } catch (InventoryException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnRefreshSupplier) {
            refreshTable();
        } else if (e.getSource() == btnAddSupplier) {
            addSupplier();
        } else if (e.getSource() == btnUpdateSupplier) {
            updateSupplier();
        } else if (e.getSource() == btnDeleteSupplier) {
            deleteSupplier();
        } else if (e.getSource() == btnLoadSupplier) {
            loadSelectedRow();
        }
    }
}
