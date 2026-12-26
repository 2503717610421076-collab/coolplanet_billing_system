package item;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.*;
import java.awt.event.ActionEvent;
import javax.swing.table.DefaultTableModel;
import item.Database.updateitemdb;
import item.Database.searchitemdb;
import home.AutoSuggest;
import java.sql.SQLException;

public class updateitemui implements ActionListener {

    DefaultTableModel model;
    JTextField snoField;
    JTextField itemNameField;
    JTextField descriptionField;
    JTextField amountField;
    Integer originalSno;
    String originalName;
    String originalDescription;
    Double originalAmount;
    boolean loadingSelection;

    public updateitemui() {

        JFrame frame = new JFrame("Update Item");
        home.FrameIcon.setIcon(frame, "images/item.png");

        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setSize(950, 900);
        frame.setResizable(false);
        frame.setLocationRelativeTo(null);

        // Title of the menu New Bill
        JLabel title = new JLabel("Update Item");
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
        snoField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                clearSelectionIfSnoChanged();
            }

            public void removeUpdate(DocumentEvent e) {
                clearSelectionIfSnoChanged();
            }

            public void changedUpdate(DocumentEvent e) {
                clearSelectionIfSnoChanged();
            }
        });

        JButton searchButton = new JButton("Search");
        searchButton.setBounds(650, 100, 100, 30);
        searchButton.addActionListener(e -> {
            try {
                if (snoField.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Enter S.No to search for an item.",
                            "Validation Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                Integer snoValue = Integer.parseInt(snoField.getText().trim());
                originalSno = null;
                originalName = null;
                originalDescription = null;
                originalAmount = null;
                new searchitemdb(model, snoValue, null, null, null);
                if (model.getRowCount() > 0) {
                    selectItem(0);
                } else {
                    clearItemDetails();
                    JOptionPane.showMessageDialog(null, "No item was found with that S.No.",
                            "Item Not Found", JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(null, "S.No must be numeric.",
                        "Validation Error", JOptionPane.ERROR_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(null, "Error searching item: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        JButton updateButton = new JButton("Update");
        updateButton.setBounds(800, 100, 100, 30);
        updateButton.addActionListener(this);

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
        model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(model);
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    selectItem(row);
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
        frame.add(updateButton);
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
            originalSno = null;
            originalName = null;
            originalDescription = null;
            originalAmount = null;
        } else if (e.getActionCommand().equals("Update")) {
            if (snoField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(null, "S.No is required to update an item.",
                        "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                Integer sno = Integer.parseInt(snoField.getText().trim());
                String name = changedValue(sno, itemNameField.getText().trim(), originalName);
                String description = changedValue(sno, descriptionField.getText().trim(), originalDescription);
                Double amount = null;
                if (!amountField.getText().trim().isEmpty()) {
                    Double enteredAmount = Double.parseDouble(amountField.getText().trim());
                    if (enteredAmount < 0) {
                        throw new NumberFormatException();
                    }
                    if (originalSno == null || !originalSno.equals(sno)
                            || !enteredAmount.equals(originalAmount)) {
                        amount = enteredAmount;
                    }
                }
                if (name == null && description == null && amount == null) {
                    JOptionPane.showMessageDialog(null, "Change at least one item detail before updating.",
                            "No Changes", JOptionPane.INFORMATION_MESSAGE);
                    return;
                }

                new updateitemdb(sno, name, description, amount);
                JOptionPane.showMessageDialog(null, "Item updated successfully!");
                new searchitemdb(model);
                for (int i = 0; i < model.getRowCount(); i++) {
                    if (Integer.parseInt(String.valueOf(model.getValueAt(i, 0))) == sno) {
                        selectItem(i);
                        break;
                    }
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(null, "S.No must be numeric and amount must be non-negative.",
                        "Validation Error", JOptionPane.ERROR_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(null, "Error updating item: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private String changedValue(Integer sno, String currentValue, String originalValue) {
        if (originalSno != null && originalSno.equals(sno)) {
            return currentValue.equals(originalValue) ? null : currentValue;
        }
        return currentValue.isEmpty() ? null : currentValue;
    }

    private void selectItem(int row) {
        originalSno = Integer.parseInt(String.valueOf(model.getValueAt(row, 0)));
        originalName = textValue(model.getValueAt(row, 1));
        originalDescription = textValue(model.getValueAt(row, 2));
        originalAmount = Double.parseDouble(String.valueOf(model.getValueAt(row, 4)));
        loadingSelection = true;
        try {
            snoField.setText(String.valueOf(originalSno));
            itemNameField.setText(originalName);
            descriptionField.setText(originalDescription);
            amountField.setText(String.valueOf(originalAmount));
        } finally {
            loadingSelection = false;
        }
    }

    private void clearSelectionIfSnoChanged() {
        if (!loadingSelection && originalSno != null
                && !String.valueOf(originalSno).equals(snoField.getText().trim())) {
            originalSno = null;
            originalName = null;
            originalDescription = null;
            originalAmount = null;
            clearItemDetails();
        }
    }

    private void clearItemDetails() {
        itemNameField.setText("");
        descriptionField.setText("");
        amountField.setText("");
    }

    private String textValue(Object value) {
        return value == null ? "" : String.valueOf(value);
    }

    public static void main(String[] args) {
        updateitemui ui = new updateitemui();
    }

}
