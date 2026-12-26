package customer;

import javax.swing.*;
import java.awt.event.*;
import java.sql.SQLException;
import java.awt.*;
import javax.swing.table.DefaultTableModel;
import customer.Database.deletecustomerdb;
import home.AutoSuggest;

public class deletecustomerui implements ActionListener {

    JTextField customernameField, customerIdField;
    JTable table;
    DefaultTableModel model;
    JButton searchButton, resetCustomerButton, deleteCustomerButton;

    public deletecustomerui() throws SQLException {

        JFrame frame = new JFrame("Delete Customer");
        home.FrameIcon.setIcon(frame, "images/customer.png");

        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setSize(950, 650);
        frame.setResizable(false);
        frame.setLocationRelativeTo(null);

        JLabel title = new JLabel("Delete Customer", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 30));
        title.setBounds(0, 20, 950, 40);

        JSeparator sep = new JSeparator(SwingConstants.HORIZONTAL);
        sep.setBounds(0, 90, 950, 2);
        sep.setBackground(Color.GRAY);
        sep.setForeground(Color.GRAY);
        sep.setOpaque(true);

        JLabel searchLabel = new JLabel("Search by Customer Name");
        searchLabel.setFont(new Font("Arial", Font.BOLD, 14));
        searchLabel.setBounds(50, 100, 220, 30);

        JLabel customernameLabel = new JLabel("Customer Name:");
        customernameLabel.setBounds(50, 140, 150, 30);
        customernameField = new JTextField();
        customernameField.setBounds(200, 140, 250, 30);
        AutoSuggest.addSuggestion(customernameField, "customer", "name");

        JLabel customerIdLabel = new JLabel("Customer ID:");
        customerIdLabel.setBounds(50, 180, 150, 30);
        customerIdField = new JTextField();
        customerIdField.setBounds(200, 180, 250, 30);

        searchButton = new JButton("Search");
        searchButton.setBounds(750, 140, 100, 30);
        resetCustomerButton = new JButton("Reset");
        resetCustomerButton.setBounds(750, 220, 100, 30);
        deleteCustomerButton = new JButton("Delete");
        deleteCustomerButton.setBounds(750, 180, 100, 30);

        searchButton.addActionListener(this);
        resetCustomerButton.addActionListener(this);
        deleteCustomerButton.addActionListener(this);

        JSeparator sep2 = new JSeparator(SwingConstants.HORIZONTAL);
        sep2.setBounds(0, 280, 950, 2);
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
                    customerIdField.setText(String.valueOf(model.getValueAt(row, 0)));
                    customernameField.setText(String.valueOf(model.getValueAt(row, 1)));
                }
            }
        });
        JScrollPane sp = new JScrollPane(table);
        sp.setBounds(50, 310, 850, 260);

        frame.setLayout(null);
        frame.add(title);
        frame.add(sep);
        frame.add(searchLabel);
        frame.add(customernameLabel);
        frame.add(customernameField);
        frame.add(customerIdLabel);
        frame.add(customerIdField);
        frame.add(searchButton);
        frame.add(resetCustomerButton);
        frame.add(deleteCustomerButton);
        frame.add(sp);
        frame.add(sep2);
        frame.setVisible(true);

        new deletecustomerdb(model, "");
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == searchButton) {
            try {
                new deletecustomerdb(model, customernameField.getText());
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(null, "Error in searching customer: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else if (e.getSource() == resetCustomerButton) {
            customernameField.setText("");
            customerIdField.setText("");
            try {
                new deletecustomerdb(model, "");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(null, "Error loading customers: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else if (e.getSource() == deleteCustomerButton) {
            Long customerId;
            try {
                customerId = Long.parseLong(customerIdField.getText().trim());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(null, "Enter or select a valid customer ID to delete.",
                        "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                deletecustomerdb.deleteCustomer(customerId);
                JOptionPane.showMessageDialog(null, "Customer deleted successfully!");
                customerIdField.setText("");
                new deletecustomerdb(model, customernameField.getText());
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(null, "Error in deleting customer: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
