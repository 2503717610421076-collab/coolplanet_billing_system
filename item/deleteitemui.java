package item;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.event.ActionEvent;
import javax.swing.table.DefaultTableModel;
import item.Database.deleteitemdb;
import item.Database.searchitemdb;
import home.AutoSuggest;
import java.sql.SQLException;

public class deleteitemui implements ActionListener {

    DefaultTableModel model;
    JTextField snoField;
    JTextField itemNameField;
    JTextField descriptionField;
    JTextField amountField;

    public deleteitemui() {

        JFrame frame = new JFrame("Delete Item");
        home.FrameIcon.setIcon(frame, "images/item.png");

        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setSize(950, 900);
        frame.setResizable(false);
        frame.setLocationRelativeTo(null);

        // Title of the menu New Bill
        JLabel title = new JLabel("Delete Item");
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
        AutoSuggest.addSuggestion(snoField, "item", "sno");

        JLabel itemName = new JLabel("Item Name");
        itemName.setBounds(200, 100, 100, 30);
        itemNameField = new JTextField();
        itemNameField.setBounds(200, 130, 100, 30);
        AutoSuggest.addSuggestion(itemNameField, "item", "name");

        JLabel description = new JLabel("Description");
        description.setBounds(350, 100, 100, 30);
        descriptionField = new JTextField();
        descriptionField.setBounds(350, 130, 100, 30);
        AutoSuggest.addSuggestion(descriptionField, "item", "description");

        JLabel amount = new JLabel("Amount");
        amount.setBounds(500, 100, 100, 30);
        amountField = new JTextField();
        amountField.setBounds(500, 130, 100, 30);
        AutoSuggest.addSuggestion(amountField, "item", "amount");

        JButton searchButton = new JButton("Search");
        searchButton.setBounds(650, 100, 100, 30);
        searchButton.addActionListener(e -> {
            try {
                Integer snoValue = snoField.getText().trim().isEmpty()
                        ? null : Integer.parseInt(snoField.getText().trim());
                Double amountValue = amountField.getText().trim().isEmpty()
                        ? null : Double.parseDouble(amountField.getText().trim());
                new searchitemdb(model, snoValue, itemNameField.getText(),
                        descriptionField.getText(), amountValue);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame, "S.No and amount must be numeric.",
                        "Validation Error", JOptionPane.ERROR_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(frame, "Error searching item: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        JButton deleteButton = new JButton("Delete");
        deleteButton.setBounds(800, 100, 100, 30);
        deleteButton.addActionListener(this);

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
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    snoField.setText(String.valueOf(model.getValueAt(row, 0)));
                    itemNameField.setText(String.valueOf(model.getValueAt(row, 1)));
                    descriptionField.setText(String.valueOf(model.getValueAt(row, 2)));
                    amountField.setText(String.valueOf(model.getValueAt(row, 4)));
                }
            }
        });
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
        frame.add(deleteButton);
        frame.add(resetButton);
        frame.add(searchButton);
        frame.add(sp);

        frame.setVisible(true);
        try {
            new searchitemdb(model);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(frame, "Error loading items: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }

    }

    public void actionPerformed(ActionEvent e) {
        if (e.getActionCommand().equals("Reset")) {
            snoField.setText("");
            itemNameField.setText("");
            descriptionField.setText("");
            amountField.setText("");
            model.setRowCount(0);
        } else if (e.getActionCommand().equals("Delete")) {
            if (snoField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(null, "S.No is required to delete.",
                        "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                Integer sno = Integer.parseInt(snoField.getText().trim());
                new deleteitemdb(sno);
                JOptionPane.showMessageDialog(null, "Item deleted successfully!");
                new searchitemdb(model);
                snoField.setText("");
                itemNameField.setText("");
                descriptionField.setText("");
                amountField.setText("");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(null, "S.No must be numeric.",
                        "Validation Error", JOptionPane.ERROR_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(null, "Error deleting item: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public static void main(String[] args) {
        deleteitemui ui = new deleteitemui();
    }

}
