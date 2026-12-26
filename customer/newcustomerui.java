package customer;

import customer.Database.newcustomerdb;
import javax.swing.*;

import java.awt.*;
import javax.swing.*;
import java.awt.event.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;

public class newcustomerui implements ActionListener {

    JButton addCustomerButton, resetButton;
    JTextField customernameField, customerphoneField, custonergstField;
    JTextArea customeraddressField;

    public newcustomerui() {
        JFrame frame = new JFrame("New Customer");
        home.FrameIcon.setIcon(frame, "images/customer.png");

        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setSize(600, 500);
        frame.setResizable(false);
        frame.setLocationRelativeTo(null);

        // Title of the menu New Customer
        JLabel title = new JLabel("New Customer", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 30));
        title.setBounds(0, 20, 600, 40);

        // separator line
        JSeparator sep = new JSeparator(SwingConstants.HORIZONTAL);
        sep.setBounds(0, 90, 600, 2);
        sep.setBackground(Color.GRAY);
        sep.setForeground(Color.GRAY);
        sep.setOpaque(true);

        // Customer Details Section
        JLabel customernameLabel = new JLabel("Customer Name:");
        customernameLabel.setBounds(50, 140, 150, 30);
        customernameField = new JTextField();
        customernameField.setBounds(200, 140, 200, 30);

        JLabel customeraddressLabel = new JLabel("Customer Address:");
        customeraddressLabel.setBounds(50, 180, 150, 30);
        customeraddressField = new JTextArea();
        customeraddressField.setLineWrap(true);
        customeraddressField.setWrapStyleWord(true);
        JScrollPane addressScroll = new JScrollPane(customeraddressField);
        addressScroll.setBounds(200, 180, 300, 30);
        addressScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

        JLabel customerphoneLabel = new JLabel("Customer Phone:");
        customerphoneLabel.setBounds(50, 220, 150, 30);
        customerphoneField = new JTextField();
        customerphoneField.setBounds(200, 220, 200, 30);

        JLabel custonergstLabel = new JLabel("Customer GSTIN:");
        custonergstLabel.setBounds(50, 260, 150, 30);
        custonergstField = new JTextField();
        custonergstField.setBounds(200, 260, 200, 30);

        addCustomerButton = new JButton("Add Customer");
        addCustomerButton.setBounds(200, 320, 150, 30);

        resetButton = new JButton("Reset");
        resetButton.setBounds(370, 320, 100, 30);

        addCustomerButton.addActionListener(this);
        resetButton.addActionListener(this);

        // Add components to the frame
        frame.add(title);
        frame.add(customernameLabel);
        frame.add(customernameField);
        frame.add(customeraddressLabel);
        frame.add(addressScroll);
        frame.add(customerphoneLabel);
        frame.add(customerphoneField);
        frame.add(custonergstLabel);
        frame.add(custonergstField);
        frame.add(addCustomerButton);
        frame.add(resetButton);
        frame.add(sep);
        frame.setLayout(null);
        frame.setVisible(true);

    }

    public void actionPerformed(ActionEvent e) {
        
        if(e.getSource()==addCustomerButton)
        {
            String name=customernameField.getText().trim();
            String address = customeraddressField.getText().trim();
            String phoneText = customerphoneField.getText().trim();
            String gstin = custonergstField.getText().trim();
            if (name.isEmpty() || address.isEmpty() || phoneText.isEmpty()) {
                JOptionPane.showMessageDialog(addCustomerButton, "Name, address, and phone are required.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            final Long phone;
            try {
                phone = Long.parseLong(phoneText);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(addCustomerButton, "Phone number must contain digits only.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            try {
                new newcustomerdb(name, address, phone, gstin);
                JOptionPane.showMessageDialog(addCustomerButton, "Customer added successfully!");
            } catch (SQLException e1) {
                JOptionPane.showMessageDialog(addCustomerButton, "Error adding customer: " + e1.getMessage(), "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
            
            customernameField.setText("");
            customeraddressField.setText("");
            customerphoneField.setText("");
            custonergstField.setText("");
        }
        else if(e.getSource()==resetButton)
        {
            customernameField.setText("");
            customeraddressField.setText("");
            customerphoneField.setText("");
            custonergstField.setText("");
        }
    }
    
    public static void main(String[] args) {
        newcustomerui ui = new newcustomerui();
    }
}
