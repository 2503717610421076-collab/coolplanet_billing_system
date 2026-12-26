package item;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.event.ActionEvent;
import javax.swing.table.DefaultTableModel;
import item.Database.newitemdb;
import java.sql.SQLException;

public class newitemui implements ActionListener {

    DefaultTableModel model;
    JTextField snoField;
    JTextField itemNameField;
    JTextField descriptionField;
    JTextField amountField;

    public newitemui() {

        JFrame frame = new JFrame("New Item");
        home.FrameIcon.setIcon(frame, "images/item.png");

        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setSize(950, 900);
        frame.setResizable(false);
        frame.setLocationRelativeTo(null);

        // Title of the menu New Bill
        JLabel title = new JLabel("New Item");
        title.setFont(new Font("Arial", Font.BOLD, 30));
        title.setBounds(400, 20, 200, 30);

        // separator line
        JSeparator sep = new JSeparator(SwingConstants.HORIZONTAL);
        sep.setBounds(0, 90, 950, 2);
        sep.setBackground(Color.GRAY);
        sep.setForeground(Color.GRAY);
        sep.setOpaque(true);

        // Items Details Section

        JLabel sno = new JLabel("S.No");
        sno.setBounds(50, 100, 100, 30);
        snoField = new JTextField();
        snoField.setBounds(50, 130, 100, 30);
        snoField.setEditable(false);

        JLabel itemName = new JLabel("Item Name");
        itemName.setBounds(200, 100, 100, 30);
        itemNameField = new JTextField();
        itemNameField.setBounds(200, 130, 100, 30);

        JLabel description = new JLabel("Description");
        description.setBounds(350, 100, 100, 30);
        descriptionField = new JTextField();
        descriptionField.setBounds(350, 130, 100, 30);

        JLabel amount = new JLabel("Amount");
        amount.setBounds(500, 100, 100, 30);
        amountField = new JTextField();
        amountField.setBounds(500, 130, 100, 30);

        JButton addButton = new JButton("Add");
        addButton.setBounds(800, 100, 100, 30);
        addButton.addActionListener(this);

        JButton resetButton = new JButton("Reset");
        resetButton.setBounds(800, 150, 100, 30);
        resetButton.addActionListener(this);
        // end of items details section

        JSeparator sep2 = new JSeparator(SwingConstants.HORIZONTAL);
        sep2.setBounds(0, 200, 950, 2);
        sep2.setBackground(Color.GRAY);
        sep2.setForeground(Color.GRAY);
        sep2.setOpaque(true);

        // Table for items
        String[] columns = { "S.No", "Item Name", "Description", "Quantity", "Amount" };
        model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);
        JScrollPane sp = new JScrollPane(table);
        sp.setBounds(50, 250, 850, 550);
        // end of table section

        frame.setLayout(null);
        frame.add(title);
        frame.add(sep, BorderLayout.NORTH);
        frame.add(sep2);
        frame.add(sno);
        frame.add(snoField);
        frame.add(itemName);
        frame.add(itemNameField);
        frame.add(amount);
        frame.add(amountField);
        frame.add(description);
        frame.add(descriptionField);
        frame.add(addButton);
        frame.add(resetButton);
        frame.add(sp);

        try {
            snoField.setText(String.valueOf(newitemdb.getNextSno()));
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(frame, "Error loading next item number: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
        frame.setVisible(true);

    }

    public void actionPerformed(ActionEvent e) {
        if (e.getActionCommand().equals("Reset")) {
            itemNameField.setText("");
            descriptionField.setText("");
            amountField.setText("");
            try {
                snoField.setText(String.valueOf(newitemdb.getNextSno()));
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(null, "Error loading next item number: " + ex.getMessage(),
                        "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        } else if (e.getActionCommand().equals("Add")) {
            if (itemNameField.getText().trim().isEmpty() || amountField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(null, "Item name and amount are required.",
                        "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            try {
                Double amount = Double.parseDouble(amountField.getText().trim());

                Integer sno = new newitemdb().addItem(itemNameField.getText().trim(),
                        descriptionField.getText().trim(), amount);

                model.addRow(new Object[] { sno, itemNameField.getText().trim(),
                        descriptionField.getText().trim(), "", amount });
                JOptionPane.showMessageDialog(null, "Item added successfully!");
                itemNameField.setText("");
                descriptionField.setText("");
                amountField.setText("");
                snoField.setText(String.valueOf(newitemdb.getNextSno()));
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(null, "Amount must be numeric.",
                        "Validation Error", JOptionPane.ERROR_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(null, "Error adding item: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    public static void main(String[] args) {
        newitemui ui = new newitemui();
    }

}
