package bill;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.event.ActionEvent;
import javax.swing.table.DefaultTableModel;
import bill.Database.newbilldb;
import bill.Database.openbilldb;
import bill.Database.updatebilldb;
import customer.Database.newcustomerdb;
import item.Database.searchitemdb;
import home.AutoSuggest;
import java.sql.SQLException;
import java.util.ArrayList;
import java.io.IOException;
import java.time.LocalDate;
import java.util.Locale;

public class newbillui {

    DefaultTableModel model;
    JTextField customernameField;
    JTextArea customeraddressField;
    JTextField custonergstField;
    JTextField customerphoneField;
    JTextField snoField;
    JTextField itemNameField;
    JTextField descriptionField;
    JTextField quantityField;
    JTextField amountField;
    JTextField hsnField;
    JTextField totalField;
    JTextField cgstField;
    JTextField sgstField;
    JTextField grandTotalField;
    JTextField billNumberField;
    boolean calculatingTotals;
    JFrame frame;
    Long savedBillNo;
    boolean readOnly;
    String savedBillName;
    LocalDate savedBillDate;

    public newbillui() {
        this(null, false);
    }

    public newbillui(Long billNo) {
        this(billNo, false);
    }

    public newbillui(Long billNo, boolean readOnly) {
        savedBillNo = billNo;
        this.readOnly = readOnly;

        frame = new JFrame(readOnly ? "Open Bill" : savedBillNo == null ? "New Bill" : "Update Bill");
        home.FrameIcon.setIcon(frame, "images/bill.png");

        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setSize(950, 900);
        frame.setResizable(false);
        frame.setLocationRelativeTo(null);
        if (!readOnly) {
            try {
                newcustomerdb.findByName("");
                searchitemdb.getItemByName("");
                if (!newcustomerdb.isPrimaryKeyReady()) {
                    JOptionPane.showMessageDialog(frame,
                            "Existing customer records contain duplicate or missing name/phone keys. "
                                    + "Existing records were preserved; duplicate new customers are blocked. "
                                    + "Resolve the old records to enable the composite name/phone primary key.",
                            "Customer Data Warning", JOptionPane.WARNING_MESSAGE);
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(frame, "Error preparing bill data: " + ex.getMessage(),
                        "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        }

        //Title of the menu New Bill
        JLabel title = new JLabel(readOnly ? "Open Bill" : savedBillNo == null ? "New Bill" : "Update Bill");
        title.setFont(new Font("Arial", Font.BOLD, 30));
        title.setBounds(400, 20, 200, 30);

        //separator line
        JSeparator sep = new JSeparator(SwingConstants.HORIZONTAL);
        sep.setBounds(0, 90, 950, 2);
        sep.setBackground(Color.GRAY);
        sep.setForeground(Color.GRAY);
        sep.setOpaque(true);
        
        //Customer Details Section
        JLabel customerLabel = new JLabel("Customer Details");
        customerLabel.setFont(new Font("Arial", Font.BOLD, 14));
        customerLabel.setBounds(50, 100, 150, 30);

        JLabel billNumberLabel = new JLabel("Bill No:");
        billNumberLabel.setBounds(730, 100, 75, 30);
        billNumberField = new JTextField();
        billNumberField.setBounds(805, 100, 95, 30);
        billNumberField.setEditable(false);

        JLabel customernameLabel = new JLabel("Customer Name:");
        customernameLabel.setBounds(50, 140, 150, 30);
        customernameField = new JTextField();
        customernameField.setBounds(200, 140, 200, 30);
        if (!readOnly) {
            AutoSuggest.addSuggestion(customernameField, "customer", "name");
        }

        JLabel customeraddressLabel = new JLabel("Customer Address:");
        customeraddressLabel.setBounds(50, 180, 150, 30);
        customeraddressField = new JTextArea();
        customeraddressField.setLineWrap(true);
        customeraddressField.setWrapStyleWord(true);
        JScrollPane addressScroll = new JScrollPane(customeraddressField);
        addressScroll.setBounds(200, 180, 300, 30);
        addressScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        addressScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        JLabel custonergstLabel = new JLabel("GSTIN:");
        custonergstLabel.setBounds(50, 220, 150, 30);
        custonergstField = new JTextField();
        custonergstField.setBounds(200, 220, 200, 30);
        JLabel customerphoneLabel = new JLabel("Phone Number:");
        customerphoneLabel.setBounds(50, 260, 150, 30);
        customerphoneField = new JTextField();
        customerphoneField.setBounds(200, 260, 200, 30);

        JButton searchButton = new JButton("Search");
        searchButton.setBounds(750, 140, 100, 30);
        searchButton.addActionListener(e -> {
            if (customernameField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Enter a customer name to search.",
                        "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                ArrayList<Object[]> customers = newcustomerdb.findByName(customernameField.getText());
                if (customers.isEmpty()) {
                    JOptionPane.showMessageDialog(frame, "Customer was not found. Add the customer first.",
                            "Customer Not Found", JOptionPane.INFORMATION_MESSAGE);
                    return;
                }

                Object[] selectedCustomer = customers.get(0);
                if (customers.size() > 1) {
                    Object[] choices = new Object[customers.size()];
                    for (int i = 0; i < customers.size(); i++) {
                        Object[] customer = customers.get(i);
                        choices[i] = customer[0] + " | " + customer[2] + " | " + customer[1];
                    }
                    Object choice = JOptionPane.showInputDialog(frame, "Select a customer:",
                            "Customer Search", JOptionPane.QUESTION_MESSAGE, null, choices, choices[0]);
                    if (choice == null) {
                        return;
                    }
                    for (int i = 0; i < choices.length; i++) {
                        if (choices[i].equals(choice)) {
                            selectedCustomer = customers.get(i);
                            break;
                        }
                    }
                }

                customernameField.setText(textValue(selectedCustomer[0]));
                customeraddressField.setText(textValue(selectedCustomer[1]));
                customerphoneField.setText(textValue(selectedCustomer[2]));
                custonergstField.setText(textValue(selectedCustomer[3]));
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(frame, "Error searching customer: " + ex.getMessage(),
                        "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JButton addCustomerButton = new JButton("Add Customer");
        addCustomerButton.setBounds(750, 180, 150, 30);
        addCustomerButton.addActionListener(e -> {
            if (customernameField.getText().trim().isEmpty()
                    || customeraddressField.getText().trim().isEmpty()
                    || customerphoneField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(frame,
                        "Customer name, address, and phone are required.",
                        "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                Long phone = Long.parseLong(customerphoneField.getText().trim());
                new newcustomerdb(customernameField.getText().trim(),
                        customeraddressField.getText().trim(), phone,
                        custonergstField.getText().trim());
                JOptionPane.showMessageDialog(frame, "Customer added successfully!");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame,
                        "Phone number must contain digits only.",
                        "Validation Error", JOptionPane.ERROR_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(frame,
                        "Error adding customer: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JButton resetCustomerButton = new JButton("Reset");
        resetCustomerButton.setBounds(750, 220, 100, 30);
        resetCustomerButton.addActionListener(e -> {
            customernameField.setText("");
            customeraddressField.setText("");
            custonergstField.setText("");
            customerphoneField.setText("");
        });
        //end of customer details section

        //separator line
        JSeparator sep2 = new JSeparator(SwingConstants.HORIZONTAL);
        sep2.setBounds(0, 310, 950, 2);
        sep2.setBackground(Color.GRAY);
        sep2.setForeground(Color.GRAY);
        sep2.setOpaque(true);

        //Items Details Section
        JLabel itemsLabel = new JLabel("Items Details");
        itemsLabel.setFont(new Font("Arial", Font.BOLD, 14));
        itemsLabel.setBounds(50, 320, 150, 30);

        JLabel sno = new JLabel("S.No");
        sno.setBounds(50, 360, 100, 30);
        snoField = new JTextField();
        snoField.setBounds(50, 390, 100, 30);
        snoField.setText("1");

        JLabel itemName = new JLabel("Item Name");
        itemName.setBounds(200, 360, 100, 30);
        itemNameField = new JTextField();
        itemNameField.setBounds(200, 390, 100, 30);
        if (!readOnly) {
            AutoSuggest.addSuggestion(itemNameField, "item", "name");
        }
        itemNameField.addActionListener(e -> {
            try {
                Object[] item = searchitemdb.getItemByName(itemNameField.getText());
                if (item != null) {
                    if (snoField.getText().trim().isEmpty()) {
                        snoField.setText(nextSerialNumber());
                    }
                    descriptionField.setText(String.valueOf(item[2]));
                    amountField.setText(String.valueOf(item[3]));
                    quantityField.setText("1");
                } else {
                    descriptionField.setText("");
                    amountField.setText("");
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(frame, "Error searching item: " + ex.getMessage(),
                        "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JLabel description = new JLabel("Description");
        description.setBounds(350, 360, 100, 30);
        descriptionField = new JTextField();
        descriptionField.setBounds(350, 390, 100, 30);

        JLabel quantity = new JLabel("Quantity");
        quantity.setBounds(500, 360, 100, 30);
        quantityField = new JTextField();
        quantityField.setBounds(500, 390, 100, 30);

        JLabel amount = new JLabel("Amount");
        amount.setBounds(650, 360, 100, 30);
        amountField = new JTextField();
        amountField.setBounds(650, 390, 100, 30);

        JButton addButton = new JButton("Add");
        addButton.setBounds(800, 360, 100, 30);
        addButton.addActionListener(e -> {
            if (itemNameField.getText().trim().isEmpty()
                    || snoField.getText().trim().isEmpty()
                    || quantityField.getText().trim().isEmpty()
                    || amountField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(frame,
                        "S.No, item name, quantity, and amount are required.",
                        "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            try {
                int serialNumber = Integer.parseInt(snoField.getText().trim());
                if (serialNumber <= 0) {
                    JOptionPane.showMessageDialog(frame, "S.No must be a positive number.",
                            "Validation Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                for (int i = 0; i < model.getRowCount(); i++) {
                    if (Integer.parseInt(String.valueOf(model.getValueAt(i, 0))) == serialNumber) {
                        JOptionPane.showMessageDialog(frame, "This S.No is already in the bill.",
                                "Validation Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                }
                Double quantityValue = Double.parseDouble(quantityField.getText().trim());
                Double amountValue = Double.parseDouble(amountField.getText().trim());
                if (quantityValue <= 0 || amountValue < 0) {
                    JOptionPane.showMessageDialog(frame, "Quantity must be positive and amount cannot be negative.",
                            "Validation Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                model.addRow(new Object[] {
                        serialNumber,
                        itemNameField.getText().trim(),
                        descriptionField.getText().trim(),
                        quantityValue,
                        amountValue,
                        quantityValue * amountValue
                });
                snoField.setText(nextSerialNumber());
                itemNameField.setText("");
                descriptionField.setText("");
                quantityField.setText("");
                amountField.setText("");
                itemNameField.requestFocusInWindow();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame,
                        "S.No, quantity, and amount must be numeric.",
                        "Validation Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JButton removeButton = new JButton("Remove");
        removeButton.setBounds(800, 400, 100, 30);
        removeButton.addActionListener(e -> {
            int serialNumber;
            try {
                serialNumber = Integer.parseInt(snoField.getText().trim());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame, "Enter a valid S.No to remove.",
                        "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            for (int i = 0; i < model.getRowCount(); i++) {
                if (Integer.parseInt(String.valueOf(model.getValueAt(i, 0))) == serialNumber) {
                    model.removeRow(i);
                    renumberItems();
                    return;
                }
            }
            JOptionPane.showMessageDialog(frame, "No item with that S.No was found.",
                    "Item Not Found", JOptionPane.INFORMATION_MESSAGE);
        });

        JButton resetButton = new JButton("Reset");
        resetButton.setBounds(800, 440, 100, 30);
        resetButton.addActionListener(e -> {
            itemNameField.setText("");
            descriptionField.setText("");
            quantityField.setText("");
            amountField.setText("");
        });
        JButton saveBillButton = new JButton(savedBillNo == null ? "Save Bill" : "Update Bill");
        saveBillButton.setBounds(50, 820, 100, 30);
        saveBillButton.addActionListener(e -> {
            boolean updating = savedBillNo != null;
            try {
                Long savedNo = saveBillRecord();
                if (savedNo != null) {
                    JOptionPane.showMessageDialog(frame,
                            (updating ? "Bill updated successfully. Bill number: "
                                    : "Bill saved successfully. Bill number: ") + savedNo);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame,
                        "Phone and bill item values must be numeric.",
                        "Validation Error", JOptionPane.ERROR_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(frame,
                        "Error saving bill: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JButton previewButton = new JButton("Generate Preview");
        previewButton.setBounds(170, 820, 140, 30);
        previewButton.addActionListener(e -> {
            if (!validateBill()) {
                return;
            }
            try {
                BillPdf.preview(frame, createBillData());
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(frame, "Error creating bill preview: " + ex.getMessage(),
                        "PDF Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        //end of items details section

        //Table for items
        String[] columns = { "S.No", "Item Name", "Description", "Quantity", "Amount", "Item Total" };
        model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(model);
        JScrollPane sp = new JScrollPane(table);
        sp.setBounds(50, 480, 850, 170);
        //end of table section

        //Total Section
        JLabel hsnLabel = new JLabel("HSN Code:");
        hsnLabel.setBounds(50, 720, 100, 30);
        hsnField = new JTextField();
        hsnField.setBounds(150, 720, 150, 30);
        JLabel totalLabel = new JLabel("Total:");
        totalLabel.setBounds(650, 670, 100, 30);
        totalField = new JTextField();
        totalField.setBounds(750, 670, 150, 30);
        JLabel cgstLabel = new JLabel("CGST:");
        cgstLabel.setBounds(650, 710, 100, 30);
        cgstField = new JTextField();
        cgstField.setBounds(750, 710, 150, 30);
        JLabel sgstLabel = new JLabel("SGST:");
        sgstLabel.setBounds(650, 750, 100, 30);
        sgstField = new JTextField();
        sgstField.setBounds(750, 750, 150, 30);
        JLabel grandTotalLabel = new JLabel("Grand Total:");
        grandTotalLabel.setBounds(650, 790, 100, 30);
        grandTotalField = new JTextField();
        grandTotalField.setBounds(750, 790, 150, 30);
        totalField.setEditable(false);
        cgstField.setEditable(false);
        sgstField.setEditable(false);
        grandTotalField.setEditable(false);
        model.addTableModelListener(e -> calculateTotals());
        //end of total section


        frame.setLayout(null);
        frame.add(title);
        frame.add(sep, BorderLayout.NORTH);
        frame.add(sep2);
        frame.add(sno);
        frame.add(snoField);
        frame.add(itemName);
        frame.add(itemNameField);
        frame.add(quantity);
        frame.add(quantityField);
        frame.add(amount);
        frame.add(amountField);
        frame.add(description);
        frame.add(descriptionField);
        frame.add(addButton);
        frame.add(removeButton);
        frame.add(resetButton);
        frame.add(saveBillButton);
        frame.add(previewButton);
        frame.add(customernameLabel);
        frame.add(customernameField);
        frame.add(customeraddressLabel);
        frame.add(addressScroll);
        frame.add(custonergstLabel);
        frame.add(custonergstField);
        frame.add(customerphoneLabel);
        frame.add(customerphoneField);
        frame.add(customerLabel);
        frame.add(billNumberLabel);
        frame.add(billNumberField);
        frame.add(itemsLabel);
        frame.add(searchButton);
        frame.add(addCustomerButton);
        frame.add(resetCustomerButton);
        frame.add(sp);
        frame.add(totalLabel);
        frame.add(cgstLabel);
        frame.add(sgstLabel);
        frame.add(grandTotalLabel);
        frame.add(hsnLabel);
        frame.add(totalField);
        frame.add(cgstField);
        frame.add(sgstField);
        frame.add(grandTotalField);
        frame.add(hsnField);
        if (readOnly) {
            customernameField.setEditable(false);
            customeraddressField.setEditable(false);
            custonergstField.setEditable(false);
            customerphoneField.setEditable(false);
            snoField.setEditable(false);
            itemNameField.setEditable(false);
            descriptionField.setEditable(false);
            quantityField.setEditable(false);
            amountField.setEditable(false);
            hsnField.setEditable(false);
            searchButton.setVisible(false);
            addCustomerButton.setVisible(false);
            resetCustomerButton.setVisible(false);
            addButton.setVisible(false);
            removeButton.setVisible(false);
            resetButton.setVisible(false);
            saveBillButton.setVisible(false);
        }
        try {
            billNumberField.setText(String.valueOf(
                    savedBillNo == null ? newbilldb.getNextBillNo() : savedBillNo));
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(frame, "Error loading bill number: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
        frame.setVisible(true);
        if (savedBillNo != null) {
            loadBill();
        }

    }

    private String nextSerialNumber() {
        int nextSerial = 1;
        if (model != null) {
            for (int i = 0; i < model.getRowCount(); i++) {
                int current = Integer.parseInt(String.valueOf(model.getValueAt(i, 0)));
                nextSerial = Math.max(nextSerial, current + 1);
            }
        }
        return String.valueOf(nextSerial);
    }

    private void renumberItems() {
        for (int i = 0; i < model.getRowCount(); i++) {
            model.setValueAt(i + 1, i, 0);
        }
        snoField.setText(String.valueOf(model.getRowCount() + 1));
    }

    private String textValue(Object value) {
        return value == null ? "" : String.valueOf(value);
    }

    private boolean validateBill() {
        if (customernameField.getText().trim().isEmpty()
                || customeraddressField.getText().trim().isEmpty()
                || customerphoneField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Customer name, address, and phone are required.",
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (model == null || model.getRowCount() == 0) {
            JOptionPane.showMessageDialog(frame, "Add at least one item before saving the bill.",
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        try {
            Long.parseLong(customerphoneField.getText().trim());
            for (int i = 0; i < model.getRowCount(); i++) {
                int serialNumber = Integer.parseInt(String.valueOf(model.getValueAt(i, 0)));
                double quantity = Double.parseDouble(String.valueOf(model.getValueAt(i, 3)));
                double amount = Double.parseDouble(String.valueOf(model.getValueAt(i, 4)));
                if (serialNumber <= 0 || quantity <= 0 || amount < 0) {
                    throw new NumberFormatException();
                }
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(frame, "Phone and bill item values must be valid numbers.",
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        calculateTotals();
        return true;
    }

    private Long saveBillRecord() throws SQLException {
        if (!validateBill()) {
            return null;
        }

        Long phone = Long.parseLong(customerphoneField.getText().trim());
        double total = parseDouble(totalField.getText(), 0.0);
        double cgst = parseDouble(cgstField.getText(), 0.0);
        double sgst = parseDouble(sgstField.getText(), 0.0);
        double grandTotal = parseDouble(grandTotalField.getText(), 0.0);
        if (savedBillNo == null) {
            savedBillNo = newbilldb.saveBill(customernameField.getText().trim(),
                    customeraddressField.getText().trim(), phone,
                    custonergstField.getText().trim(), hsnField.getText().trim(),
                    total, cgst, sgst, grandTotal, model);
        } else {
            new updatebilldb(savedBillNo, customernameField.getText().trim(),
                    customeraddressField.getText().trim(), phone,
                    custonergstField.getText().trim(), hsnField.getText().trim(),
                    total, cgst, sgst, grandTotal, model);
        }
        billNumberField.setText(String.valueOf(savedBillNo));
        return savedBillNo;
    }

    private void loadBill() {
        try {
            Object[] header = openbilldb.getBillHeader(savedBillNo);
            if (header == null) {
                JOptionPane.showMessageDialog(frame, "Bill number was not found.",
                        "Bill Not Found", JOptionPane.ERROR_MESSAGE);
                frame.dispose();
                return;
            }

            customernameField.setText(textValue(header[0]));
            customeraddressField.setText(textValue(header[1]));
            customerphoneField.setText(textValue(header[2]));
            custonergstField.setText(textValue(header[3]));
            hsnField.setText(textValue(header[4]));
            savedBillName = textValue(header[9]);
            if (header[10] instanceof java.sql.Date) {
                savedBillDate = ((java.sql.Date) header[10]).toLocalDate();
            }
            openbilldb.getBillDetails(savedBillNo, model);
            calculateTotals();
            snoField.setText(readOnly ? "" : nextSerialNumber());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(frame, "Error loading bill: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private BillPdf.BillData createBillData() {
        calculateTotals();
        BillPdf.BillData bill = new BillPdf.BillData();
        bill.customerName = customernameField.getText().trim();
        bill.customerAddress = customeraddressField.getText().trim();
        bill.phone = customerphoneField.getText().trim();
        bill.gstin = custonergstField.getText().trim();
        LocalDate billDate = readOnly && savedBillDate != null ? savedBillDate : LocalDate.now();
        String year = String.format(Locale.ROOT, "%02d", billDate.getYear() % 100);
        bill.billNumber = billNumberField.getText().trim() + "/" + year;
        bill.billName = readOnly && savedBillName != null && !savedBillName.isEmpty()
                ? savedBillName : bill.customerName + "_" + billDate + "_" + billNumberField.getText().trim();
        bill.billDate = billDate;
        bill.hsnCode = hsnField.getText().trim();
        bill.total = parseDouble(totalField.getText(), 0.0);
        bill.cgst = parseDouble(cgstField.getText(), 0.0);
        bill.sgst = parseDouble(sgstField.getText(), 0.0);
        bill.grandTotal = parseDouble(grandTotalField.getText(), 0.0);
        bill.items = model;
        return bill;
    }

    private Double parseDouble(String value, Double defaultValue) throws NumberFormatException {
        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }
        return Double.parseDouble(value.trim());
    }

    private void calculateTotals() {
        if (calculatingTotals || totalField == null) {
            return;
        }

        calculatingTotals = true;
        double total = 0;
        try {
            if (model != null) {
                for (int i = 0; i < model.getRowCount(); i++) {
                    double quantity = Double.parseDouble(String.valueOf(model.getValueAt(i, 3)));
                    double amount = Double.parseDouble(String.valueOf(model.getValueAt(i, 4)));
                    double itemTotal = quantity * amount;
                    model.setValueAt(itemTotal, i, 5);
                    total += itemTotal;
                }

                double cgst = total * 0.09;
                double sgst = total * 0.09;
                totalField.setText(String.format("%.2f", total));
                cgstField.setText(String.format("%.2f", cgst));
                sgstField.setText(String.format("%.2f", sgst));
                grandTotalField.setText(String.format("%.2f", total + cgst + sgst));
            }
        } finally {
            calculatingTotals = false;
        }
    }

}

/*class test {
    public static void main(String[] args) {
        newbillui ui = new newbillui();
    }
}
*/