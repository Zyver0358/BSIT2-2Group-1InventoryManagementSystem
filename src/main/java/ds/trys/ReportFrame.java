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

public class ReportFrame extends JFrame implements ActionListener {
    private static final String[] LOW_COLUMNS = {"Product ID", "Name", "Quantity", "Supplier ID", "Supplier Name", "Price"};
    private static final String[] RESTOCK_COLUMNS = {"Product ID", "Name", "Quantity", "Order Qty", "Supplier ID", "Supplier Name", "Unit Price", "Est. Cost"};

    private final InventoryManager manager;

    private JTable reportTable;
    private JScrollPane reportScroll;
    private JTextField txtThreshold, txtTarget;
    private JLabel lbThreshold, lbTarget, lbSummary;
    private JButton btnLowStock, btnRestock;

    public ReportFrame(InventoryManager manager) {
        this.manager = manager;
        setTitle(manager.isAdmin() ? "Stock Reports [Admin]" : "Low-Stock Report [Staff]");
        setSize(750, 440);
        setLayout(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        lbThreshold = new JLabel("Low stock at or below:");
        lbThreshold.setBounds(10, 10, 140, 30);
        add(lbThreshold);
        txtThreshold = new JTextField(String.valueOf(InventoryManager.LOW_STOCK_THRESHOLD));
        txtThreshold.setBounds(150, 10, 50, 30);
        add(txtThreshold);

        lbTarget = new JLabel("Restock up to:");
        lbTarget.setBounds(215, 10, 90, 30);
        add(lbTarget);
        txtTarget = new JTextField(String.valueOf(InventoryManager.RESTOCK_TARGET));
        txtTarget.setBounds(305, 10, 50, 30);
        add(txtTarget);

        btnLowStock = new JButton("Low-Stock Report");
        btnLowStock.setBounds(380, 10, 150, 30);
        add(btnLowStock);

        btnRestock = new JButton("Restock Report");
        btnRestock.setBounds(540, 10, 150, 30);
        add(btnRestock);

        reportTable = new JTable(new DefaultTableModel(LOW_COLUMNS, 0));

        reportTable.setDefaultEditor(Object.class, null);
        reportScroll = new JScrollPane(reportTable);
        reportScroll.setBounds(10, 55, 715, 300);
        add(reportScroll);

        lbSummary = new JLabel(" ");
        lbSummary.setBounds(10, 360, 715, 25);
        add(lbSummary);

        btnLowStock.addActionListener(this);
        btnRestock.addActionListener(this);

        if (!manager.isAdmin()) {
            btnRestock.setEnabled(false);
            txtTarget.setEnabled(false);
        }
        showLowStockReport();
    }

    private int readWholeNumber(JTextField field, String label) throws InventoryException {
        try {
            int value = Integer.parseInt(field.getText().trim());
            if (value < 0) throw new NumberFormatException();
            return value;
        } catch (NumberFormatException ex) {
            throw new InventoryException(label + " must be a whole number (0 or more).");
        }
    }

    private void showLowStockReport() {
        try {
            int threshold = readWholeNumber(txtThreshold, "Low-stock level");
            manager.loadData();
            ArrayList<Product> items = manager.getLowStockProducts(threshold);

            DefaultTableModel model = new DefaultTableModel(LOW_COLUMNS, 0);
            for (Product p : items) {
                model.addRow(new Object[]{p.getId(), p.getName(), p.getQuantity(), p.getSupplier(),
                    manager.getSupplierName(p.getSupplier()), String.format("%.2f", p.getPrice())});
            }
            reportTable.setModel(model);
            lbSummary.setText(items.isEmpty()
                    ? "All products are fully stocked (Quantity > " + threshold + ")."
                    : items.size() + " product(s) with Quantity <= " + threshold + ".");
        } catch (InventoryException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showRestockReport() {
        try {
            int threshold = readWholeNumber(txtThreshold, "Low-stock level");
            int target = readWholeNumber(txtTarget, "Restock target");
            if (target <= threshold) {
                throw new InventoryException("The restock target must be higher than the low-stock level.");
            }
            manager.loadData();
            ArrayList<Product> items = manager.getRestockProducts(threshold);

            DefaultTableModel model = new DefaultTableModel(RESTOCK_COLUMNS, 0);
            double total = 0;
            for (Product p : items) {
                double cost = manager.restockCost(p, target);
                total += cost;
                model.addRow(new Object[]{p.getId(), p.getName(), p.getQuantity(), manager.restockQuantity(p, target),
                    p.getSupplier(), manager.getSupplierName(p.getSupplier()),
                    String.format("%.2f", p.getPrice()), String.format("%.2f", cost)});
            }
            reportTable.setModel(model);
            lbSummary.setText(items.isEmpty()
                    ? "No products need restocking (Quantity > " + threshold + ")."
                    : items.size() + " product(s) to restock (lowest stock first). Total estimated cost: PHP " + String.format("%.2f", total));
        } catch (InventoryException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnLowStock) {
            showLowStockReport();
        } else if (e.getSource() == btnRestock) {
            showRestockReport();
        }
    }
}
