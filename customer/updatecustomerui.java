package customer;

import javax.swing.*;
import java.awt.event.*;
import java.sql.SQLException;
import java.awt.*;
import javax.swing.table.DefaultTableModel;
import customer.Database.updatecustomerdb;
import home.AutoSuggest;

public class updatecustomerui implements ActionListener {

    JTextField customerIdField, customernameField, custonergstField, customerphoneField;
    JTextArea customeraddressField;
    JTable table;
    DefaultTableModel model;
    JButton searchButton, resetCustomerButton, updateCustomerButton;

    public updatecustomerui() throws SQLException {

        JFrame frame = new JFrame("Update Customer");
        home.FrameIcon.setIcon(frame, "images/customer.png");

        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setSize(950, 700);
        frame.setResizable(false);
        frame.setLocationRelativeTo(null);

        JLabel title = new JLabel("Update Customer", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 30));
        title.setBounds(0, 20, 950, 40);

        JSeparator sep = new JSeparator(SwingConstants.HORIZONTAL);
        sep.setBounds(0, 90, 950, 2);
        sep.setBackground(Color.GRAY);
        sep.setForeground(Color.GRAY);
        sep.setOpaque(true);

        JLabel searchLabel = new JLabel("Update Customer");
        searchLabel.setFont(new Font("Arial", Font.BOLD, 14));
        searchLabel.setBounds(50, 100, 150, 30);

        JLabel customernameLabel = new JLabel("Customer Name:");
        customernameLabel.setBounds(50, 140, 150, 30);
        customernameField = new JTextField();
        customernameField.setBounds(200, 140, 200, 30);
        AutoSuggest.addSuggestion(customernameField, "customer", "name");

        JLabel customerIdLabel = new JLabel("Customer ID:");
        customerIdLabel.setBounds(50, 180, 150, 30);
        customerIdField = new JTextField();
        customerIdField.setBounds(200, 180, 200, 30);

        JLabel customeraddressLabel = new JLabel("Customer Address:");
        customeraddressLabel.setBounds(50, 220, 150, 30);
        customeraddressField = new JTextArea();
        customeraddressField.setLineWrap(true);
        customeraddressField.setWrapStyleWord(true);
        JScrollPane addressScroll = new JScrollPane(customeraddressField);
        addressScroll.setBounds(200, 220, 300, 50);
        addressScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        addressScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        AutoSuggest.addSuggestion(customeraddressField, "customer", "address");

        JLabel custonergstLabel = new JLabel("GSTIN:");
        custonergstLabel.setBounds(50, 280, 150, 30);
        custonergstField = new JTextField();
        custonergstField.setBounds(200, 280, 200, 30);
        AutoSuggest.addSuggestion(custonergstField, "customer", "gstin");

        JLabel customerphoneLabel = new JLabel("Phone Number:");
        customerphoneLabel.setBounds(50, 320, 150, 30);
        customerphoneField = new JTextField();
        customerphoneField.setBounds(200, 320, 200, 30);
        AutoSuggest.addSuggestion(customerphoneField, "customer", "phone");

        searchButton = new JButton("Search");
        searchButton.setBounds(750, 140, 100, 30);
        resetCustomerButton = new JButton("Reset");
        resetCustomerButton.setBounds(750, 220, 100, 30);
        updateCustomerButton = new JButton("Update");
        updateCustomerButton.setBounds(750, 180, 100, 30);

        searchButton.addActionListener(this);
        resetCustomerButton.addActionListener(this);
        updateCustomerButton.addActionListener(this);

        JSeparator sep2 = new JSeparator(SwingConstants.HORIZONTAL);
        sep2.setBounds(0, 380, 950, 2);
        sep2.setBackground(Color.GRAY);
        sep2.setForeground(Color.GRAY);
        sep2.setOpaque(true);

        String[] columns = { "Customer ID", "Name", "Address", "GSTIN", "Phone Number" };
        model = new DefaultTableModel(columns, 0);
        table = new JTable(model);
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    customerIdField.setText(textValue(model.getValueAt(row, 0)));
                    customernameField.setText(textValue(model.getValueAt(row, 1)));
                    customeraddressField.setText(textValue(model.getValueAt(row, 2)));
                    custonergstField.setText(textValue(model.getValueAt(row, 3)));
                    customerphoneField.setText(textValue(model.getValueAt(row, 4)));
                }
            }
        });
        JScrollPane sp = new JScrollPane(table);
        sp.setBounds(50, 410, 850, 230);

        frame.setLayout(null);
        frame.add(title);
        frame.add(sep);
        frame.add(searchLabel);
        frame.add(customernameLabel);
        frame.add(customernameField);
        frame.add(customerIdLabel);
        frame.add(customerIdField);
        frame.add(customeraddressLabel);
        frame.add(addressScroll);
        frame.add(custonergstLabel);
        frame.add(custonergstField);
        frame.add(customerphoneLabel);
        frame.add(customerphoneField);
        frame.add(searchButton);
        frame.add(updateCustomerButton);
        frame.add(resetCustomerButton);
        frame.add(sp);
        frame.add(sep2);

        frame.setVisible(true);
        new updatecustomerdb(model, "", "", null, "");
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == searchButton) {
            try {
                new updatecustomerdb(model, customernameField.getText(), "", null, "");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(null, "Error in searching customer: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else if (e.getSource() == resetCustomerButton) {
            customerIdField.setText("");
            customernameField.setText("");
            customeraddressField.setText("");
            custonergstField.setText("");
            customerphoneField.setText("");
        } else if (e.getSource() == updateCustomerButton) {
            Long customerId;
            Long phone = null;
            try {
                customerId = Long.parseLong(customerIdField.getText().trim());
                if (!customerphoneField.getText().trim().isEmpty()) {
                    phone = Long.parseLong(customerphoneField.getText().trim());
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(null, "Customer ID and phone number must contain digits only.",
                        "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                updatecustomerdb.updateCustomer(customerId, customernameField.getText(),
                        customeraddressField.getText(), phone, custonergstField.getText());
                JOptionPane.showMessageDialog(null, "Customer updated successfully!");
                new updatecustomerdb(model, customernameField.getText(), "", null, "");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(null, "Error in updating customer: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private String textValue(Object value) {
        return value == null ? "" : String.valueOf(value);
    }
}
