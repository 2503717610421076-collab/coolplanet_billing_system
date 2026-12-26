
package customer;

import javax.swing.*;
import java.awt.event.*;
import java.sql.SQLException;
import java.awt.*;
import javax.swing.table.DefaultTableModel;
import customer.Database.listcustomerdb;
import home.AutoSuggest;

public class listcustomerui implements ActionListener {

    JTextField customernameField, custonergstField, customerphoneField;
    JTextArea customeraddressField;
    JTable table;
    DefaultTableModel model;
    JButton searchButton, resetCustomerButton;

    public listcustomerui() throws SQLException {

        JFrame frame = new JFrame("Open Bill");
        home.FrameIcon.setIcon(frame, "images/customer.png");

        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setSize(950, 700);
        frame.setResizable(false);
        frame.setLocationRelativeTo(null);

        // Title of the menu New Bill
        JLabel title = new JLabel("Customer List", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 30));
        title.setBounds(0, 20, 950, 40);

        // separator line
        JSeparator sep = new JSeparator(SwingConstants.HORIZONTAL);
        sep.setBounds(0, 90, 950, 2);
        sep.setBackground(Color.GRAY);
        sep.setForeground(Color.GRAY);
        sep.setOpaque(true);

        // Customer Search Section
        JLabel searchLabel = new JLabel("Search Customer");
        searchLabel.setFont(new Font("Arial", Font.BOLD, 14));
        searchLabel.setBounds(50, 100, 150, 30);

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
        addressScroll.setBounds(200, 180, 300, 50);
        addressScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        addressScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        AutoSuggest.addSuggestion(customeraddressField, "customer", "address");

        JLabel custonergstLabel = new JLabel("GSTIN:");
        custonergstLabel.setBounds(50, 240, 150, 30);
        custonergstField = new JTextField();
        custonergstField.setBounds(200, 240, 200, 30);
        JLabel customerphoneLabel = new JLabel("Phone Number:");
        customerphoneLabel.setBounds(50, 280, 150, 30);
        customerphoneField = new JTextField();
        customerphoneField.setBounds(200, 280, 200, 30);
        AutoSuggest.addSuggestion(customernameField, "customer", "name");
        AutoSuggest.addSuggestion(custonergstField, "customer", "gstin");
        AutoSuggest.addSuggestion(customerphoneField, "customer", "phone");

        searchButton = new JButton("Search");
        searchButton.setBounds(750, 140, 100, 30);

        resetCustomerButton = new JButton("Reset");
        resetCustomerButton.setBounds(750, 220, 100, 30);
        // end of customer search section

        searchButton.addActionListener(this);
        resetCustomerButton.addActionListener(this);

        // separator line
        JSeparator sep2 = new JSeparator(SwingConstants.HORIZONTAL);
        sep2.setBounds(0, 350, 950, 2);
        sep2.setBackground(Color.GRAY);
        sep2.setForeground(Color.GRAY);
        sep2.setOpaque(true);

        // Table for items
        String[] columns = { "Customer ID", "Name", "Address", "GSTIN", "Phone Number" };
        model = new DefaultTableModel(columns, 0);
        table = new JTable(model);
        JScrollPane sp = new JScrollPane(table);
        sp.setBounds(50, 400, 850, 230);
        // end of table section

        frame.setLayout(null);
        frame.add(title);
        frame.add(sep);
        frame.add(searchLabel);
        frame.add(customernameLabel);
        frame.add(customernameField);
        frame.add(customeraddressLabel);
        frame.add(addressScroll);
        frame.add(custonergstLabel);
        frame.add(custonergstField);
        frame.add(customerphoneLabel);
        frame.add(customerphoneField);
        frame.add(searchButton);
        frame.add(resetCustomerButton);
        frame.add(sp);
        frame.add(sep2);

        frame.setVisible(true);

        new listcustomerdb(model);

    }

    public void actionPerformed(ActionEvent e) {
        
        if(e.getSource()==searchButton)
        {
            String name = customernameField.getText();
            String address = customeraddressField.getText();
            String gstin = custonergstField.getText();
            Long phone = null;
            if(!customerphoneField.getText().isEmpty())
            {
                try {
                    phone = Long.parseLong(customerphoneField.getText().trim());
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(null, "Phone number must contain digits only.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }
            
            try {
                new listcustomerdb(model, name, address, phone, gstin);
            } catch (SQLException e1) {
                JOptionPane.showMessageDialog(null, "Error in searching customer: " + e1.getMessage(), "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
            
            customernameField.setText("");
            customeraddressField.setText("");
            custonergstField.setText("");
            customerphoneField.setText("");
        }
        else if(e.getSource()==resetCustomerButton)
        {
            customernameField.setText("");
            customeraddressField.setText("");
            custonergstField.setText("");
            customerphoneField.setText("");
            
            try {
                new listcustomerdb(model);
            } catch (SQLException e1) {
                JOptionPane.showMessageDialog(null, "Error in searching customer: " + e1.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /*public static void main(String[] args) {
        listcustomerui ui = new listcustomerui();
    }*/

}

/*
 * class test {
 * public static void main(String[] args) {
 * openbillui ui = new openbillui();
 * }
 * }
 */