package bill;

import bill.Database.openbilldb;
import bill.Database.updatebilldb;

import java.awt.Font;
import java.sql.SQLException;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

public class billdetailsui {

    private Long billNo;
    private JFrame frame;
    private JTextField nameField;
    private JTextField addressField;
    private JTextField phoneField;
    private JTextField gstinField;
    private JTextField hsnField;
    private JTextField totalField;
    private JTextField cgstField;
    private JTextField sgstField;
    private JTextField grandTotalField;
    private DefaultTableModel model;
    private JTable table;
    private boolean updatingTotals;
    private boolean totalsValid = true;

    public billdetailsui(Long billNo, boolean editable) {

        this.billNo = billNo;
        frame = new JFrame(editable ? "Update Bill" : "Bill Details");
        home.FrameIcon.setIcon(frame, "images/bill.png");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setSize(950, 760);
        frame.setResizable(false);
        frame.setLocationRelativeTo(null);

        JLabel title = new JLabel("Bill Number: " + billNo, SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setBounds(0, 15, 950, 35);

        JLabel nameLabel = new JLabel("Customer Name:");
        nameLabel.setBounds(40, 75, 130, 25);
        nameField = new JTextField();
        nameField.setBounds(170, 75, 220, 25);

        JLabel addressLabel = new JLabel("Address:");
        addressLabel.setBounds(420, 75, 100, 25);
        addressField = new JTextField();
        addressField.setBounds(520, 75, 350, 25);

        JLabel phoneLabel = new JLabel("Phone:");
        phoneLabel.setBounds(40, 115, 130, 25);
        phoneField = new JTextField();
        phoneField.setBounds(170, 115, 220, 25);

        JLabel gstinLabel = new JLabel("GSTIN:");
        gstinLabel.setBounds(420, 115, 100, 25);
        gstinField = new JTextField();
        gstinField.setBounds(520, 115, 220, 25);

        JLabel hsnLabel = new JLabel("HSN Code:");
        hsnLabel.setBounds(40, 155, 130, 25);
        hsnField = new JTextField();
        hsnField.setBounds(170, 155, 220, 25);

        String[] columns = { "S.No", "Item Name", "Description", "Quantity", "Amount", "Item Total" };
        model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) {
                return editable && column > 0 && column < 5;
            }
        };
        table = new JTable(model);
        model.addTableModelListener(e -> updateTotals());
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBounds(40, 205, 850, 330);

        JLabel totalLabel = new JLabel("Total:");
        totalLabel.setBounds(630, 550, 100, 25);
        totalField = new JTextField();
        totalField.setBounds(740, 550, 150, 25);

        JLabel cgstLabel = new JLabel("CGST:");
        cgstLabel.setBounds(630, 585, 100, 25);
        cgstField = new JTextField();
        cgstField.setBounds(740, 585, 150, 25);

        JLabel sgstLabel = new JLabel("SGST:");
        sgstLabel.setBounds(630, 620, 100, 25);
        sgstField = new JTextField();
        sgstField.setBounds(740, 620, 150, 25);

        JLabel grandTotalLabel = new JLabel("Grand Total:");
        grandTotalLabel.setBounds(630, 655, 100, 25);
        grandTotalField = new JTextField();
        grandTotalField.setBounds(740, 655, 150, 25);

        JButton deleteItemButton = new JButton("Remove Item");
        deleteItemButton.setBounds(40, 550, 130, 30);
        deleteItemButton.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                model.removeRow(row);
                for (int i = 0; i < model.getRowCount(); i++) {
                    model.setValueAt(i + 1, i, 0);
                }
                updateTotals();
            } else {
                JOptionPane.showMessageDialog(frame, "Select an item row first.",
                        "Validation Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JButton addItemButton = new JButton("Add Item");
        addItemButton.setBounds(180, 550, 100, 30);
        addItemButton.addActionListener(e -> addItem());

        JButton saveButton = new JButton("Save Changes");
        saveButton.setBounds(40, 620, 150, 35);
        saveButton.addActionListener(e -> saveChanges());
        saveButton.setVisible(editable);

        totalField.setEditable(false);
        cgstField.setEditable(false);
        sgstField.setEditable(false);
        grandTotalField.setEditable(false);
        nameField.setEditable(editable);
        addressField.setEditable(editable);
        phoneField.setEditable(editable);
        gstinField.setEditable(editable);
        hsnField.setEditable(editable);
        deleteItemButton.setVisible(editable);
        addItemButton.setVisible(editable);

        frame.setLayout(null);
        frame.add(title);
        frame.add(nameLabel);
        frame.add(nameField);
        frame.add(addressLabel);
        frame.add(addressField);
        frame.add(phoneLabel);
        frame.add(phoneField);
        frame.add(gstinLabel);
        frame.add(gstinField);
        frame.add(hsnLabel);
        frame.add(hsnField);
        frame.add(scroll);
        frame.add(totalLabel);
        frame.add(totalField);
        frame.add(cgstLabel);
        frame.add(cgstField);
        frame.add(sgstLabel);
        frame.add(sgstField);
        frame.add(grandTotalLabel);
        frame.add(grandTotalField);
        frame.add(deleteItemButton);
        frame.add(addItemButton);
        frame.add(saveButton);

        loadBill();
        frame.setVisible(true);
    }

    private void loadBill() {
        try {
            Object[] header = openbilldb.getBillHeader(billNo);
            if (header == null) {
                JOptionPane.showMessageDialog(frame, "Bill number was not found.",
                        "Bill Not Found", JOptionPane.ERROR_MESSAGE);
                frame.dispose();
                return;
            }

            nameField.setText(String.valueOf(header[0]));
            addressField.setText(String.valueOf(header[1]));
            phoneField.setText(String.valueOf(header[2]));
            gstinField.setText(String.valueOf(header[3]));
            hsnField.setText(String.valueOf(header[4]));
            openbilldb.getBillDetails(billNo, model);
            updateTotals();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(frame, "Error loading bill: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateTotals() {
        if (updatingTotals) {
            return;
        }

        updatingTotals = true;
        totalsValid = true;
        double total = 0;
        try {
            for (int i = 0; i < model.getRowCount(); i++) {
                double quantity = Double.parseDouble(String.valueOf(model.getValueAt(i, 3)));
                double amount = Double.parseDouble(String.valueOf(model.getValueAt(i, 4)));
                if (quantity <= 0 || amount < 0) {
                    totalsValid = false;
                    return;
                }
                double itemTotal = quantity * amount;
                model.setValueAt(itemTotal, i, 5);
                total += itemTotal;
            }

            totalField.setText(String.format("%.2f", total));
            cgstField.setText(String.format("%.2f", total * 0.09));
            sgstField.setText(String.format("%.2f", total * 0.09));
            grandTotalField.setText(String.format("%.2f", total * 1.18));
        } catch (NumberFormatException ex) {
            totalsValid = false;
        } finally {
            updatingTotals = false;
        }
    }

    private void addItem() {
        JTextField name = new JTextField();
        JTextField description = new JTextField();
        JTextField quantity = new JTextField("1");
        JTextField amount = new JTextField();

        Object[] fields = {
                "Item Name:", name,
                "Description:", description,
                "Quantity:", quantity,
                "Amount:", amount
        };
        int result = JOptionPane.showConfirmDialog(frame, fields, "Add Bill Item",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        if (name.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Item name is required.",
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            double itemQuantity = Double.parseDouble(quantity.getText().trim());
            double itemAmount = Double.parseDouble(amount.getText().trim());
            if (itemQuantity <= 0 || itemAmount < 0) {
                throw new NumberFormatException();
            }
            model.addRow(new Object[] { nextSerialNumber(), name.getText().trim(),
                    description.getText().trim(), itemQuantity, itemAmount, itemQuantity * itemAmount });
            updateTotals();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(frame, "Quantity must be positive and amount must be non-negative numeric values.",
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private int nextSerialNumber() {
        int nextSerial = 1;
        for (int i = 0; i < model.getRowCount(); i++) {
            int current = Integer.parseInt(String.valueOf(model.getValueAt(i, 0)));
            nextSerial = Math.max(nextSerial, current + 1);
        }
        return nextSerial;
    }

    private void saveChanges() {
        if (nameField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Customer name is required.",
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            if (table.isEditing()) {
                table.getCellEditor().stopCellEditing();
            }
            updateTotals();
            if (!totalsValid) {
                JOptionPane.showMessageDialog(frame, "Quantity and amount must be numeric.",
                        "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            Long phone = phoneField.getText().trim().isEmpty()
                    ? null : Long.parseLong(phoneField.getText().trim());
            new updatebilldb(billNo, nameField.getText().trim(), addressField.getText().trim(),
                    phone, gstinField.getText().trim(), hsnField.getText().trim(),
                    Double.parseDouble(totalField.getText()),
                    Double.parseDouble(cgstField.getText()),
                    Double.parseDouble(sgstField.getText()),
                    Double.parseDouble(grandTotalField.getText()), model);
            JOptionPane.showMessageDialog(frame, "Bill updated successfully.");
            frame.dispose();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(frame, "Phone number must be numeric.",
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(frame, "Error updating bill: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
