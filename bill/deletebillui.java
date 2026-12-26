package bill;

import bill.Database.deletebilldb;
import bill.Database.openbilldb;
import home.AutoSuggest;

import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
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

public class deletebillui {

    JTextField customernameField;
    JTextField billNumberField;
    JTable table;
    DefaultTableModel model;

    public deletebillui() {

        JFrame frame = new JFrame("Delete Bill");
        home.FrameIcon.setIcon(frame, "images/bill.png");

        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setSize(950, 700);
        frame.setResizable(false);
        frame.setLocationRelativeTo(null);

        JLabel title = new JLabel("Delete Bill", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 30));
        title.setBounds(0, 20, 950, 40);

        JLabel nameLabel = new JLabel("Customer Name:");
        nameLabel.setBounds(50, 100, 150, 30);
        customernameField = new JTextField();
        customernameField.setBounds(200, 100, 220, 30);
        AutoSuggest.addSuggestion(customernameField, "bill", "customer_name");

        JLabel billNumberLabel = new JLabel("Bill Number:");
        billNumberLabel.setBounds(450, 100, 100, 30);
        billNumberField = new JTextField();
        billNumberField.setBounds(550, 100, 150, 30);
        AutoSuggest.addSuggestion(billNumberField, "bill", "bill_no");

        JButton searchButton = new JButton("Search");
        searchButton.setBounds(720, 100, 100, 30);
        searchButton.addActionListener(e -> searchBills(frame));

        JButton deleteButton = new JButton("Delete");
        deleteButton.setBounds(830, 100, 80, 30);
        deleteButton.addActionListener(e -> deleteBill(frame));

        String[] columns = { "S.No", "Bill Number", "Bill Name", "Customer Name", "Date", "Grand Total" };
        model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (table.getSelectedRow() >= 0) {
                    int row = table.convertRowIndexToModel(table.getSelectedRow());
                    billNumberField.setText(String.valueOf(model.getValueAt(row, 1)));
                }
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBounds(40, 170, 870, 440);

        frame.setLayout(null);
        frame.add(title);
        frame.add(nameLabel);
        frame.add(customernameField);
        frame.add(billNumberLabel);
        frame.add(billNumberField);
        frame.add(searchButton);
        frame.add(deleteButton);
        frame.add(scroll);
        frame.setVisible(true);

        loadAllBills(frame);
    }

    private void searchBills(JFrame frame) {
        try {
            Long billNo = null;
            if (!billNumberField.getText().trim().isEmpty()) {
                billNo = Long.parseLong(billNumberField.getText().trim());
            }

            if (customernameField.getText().trim().isEmpty() && billNo == null) {
                new openbilldb(model);
            } else {
                new openbilldb(model, customernameField.getText(), billNo);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(frame, "Bill number must be numeric.",
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(frame, "Error searching bills: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteBill(JFrame frame) {
        if (billNumberField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Bill number is required to delete a bill.",
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            Long billNo = Long.parseLong(billNumberField.getText().trim());
            new deletebilldb(billNo);
            JOptionPane.showMessageDialog(frame, "Bill deleted successfully.");
            billNumberField.setText("");
            if (customernameField.getText().trim().isEmpty()) {
                loadAllBills(frame);
            } else {
                searchBills(frame);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(frame, "Bill number must be numeric.",
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(frame, "Error deleting bill: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadAllBills(JFrame frame) {
        try {
            new openbilldb(model);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(frame, "Error loading bills: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
