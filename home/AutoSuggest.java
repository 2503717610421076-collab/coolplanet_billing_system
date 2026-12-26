package home;

import home.Database.homedb;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javax.swing.DefaultListModel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JPopupMenu;
import javax.swing.JTextField;
import javax.swing.text.JTextComponent;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class AutoSuggest {

    public static void addSuggestion(JTextComponent field, String table, String column) {

        JPopupMenu popup = new JPopupMenu();
        popup.setFocusable(false);
        DefaultListModel<String> model = new DefaultListModel<>();
        JList<String> suggestions = new JList<>(model);
        suggestions.setFocusable(false);
        boolean[] failed = { false };
        popup.add(new JScrollPane(suggestions));
        Timer timer = new Timer(250, null);

        suggestions.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 1 && suggestions.getSelectedValue() != null) {
                    timer.stop();
                    field.setText(suggestions.getSelectedValue());
                    timer.stop();
                    popup.setVisible(false);
                }
            }
        });

        timer.addActionListener(e -> {
            if (failed[0]) {
                return;
            }

            String value = field.getText().trim();
            if (value.isEmpty() || !field.isShowing()) {
                popup.setVisible(false);
                return;
            }

            model.clear();
            String queryText = "select distinct to_char(" + column + ") as suggestion from "
                    + table + " where lower(to_char(" + column + ")) like ? "
                    + "and rownum <= 8 order by suggestion";

            try (Connection con = homedb.getConnection();
                 PreparedStatement query = con.prepareStatement(queryText)) {
                query.setString(1, value.toLowerCase() + "%");
                try (ResultSet rs = query.executeQuery()) {
                    while (rs.next()) {
                        model.addElement(rs.getString("suggestion"));
                    }
                }
            } catch (SQLException ex) {
                failed[0] = true;
                popup.setVisible(false);
                JOptionPane.showMessageDialog(field,
                        "Error loading suggestions: " + ex.getMessage(),
                        "Database Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (model.isEmpty()) {
                popup.setVisible(false);
            } else {
                suggestions.setSelectedIndex(0);
                popup.setPopupSize(field.getWidth(), Math.min(160, model.size() * 22 + 4));
                popup.show(field, 0, field.getHeight());
                field.requestFocusInWindow();
            }
        });

        timer.setRepeats(false);
        field.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                timer.restart();
            }

            public void removeUpdate(DocumentEvent e) {
                timer.restart();
            }

            public void changedUpdate(DocumentEvent e) {
                timer.restart();
            }
        });

        if (field instanceof JTextField) {
            ((JTextField) field).addActionListener(e -> {
                if (popup.isVisible() && suggestions.getSelectedValue() != null) {
                    timer.stop();
                    field.setText(suggestions.getSelectedValue());
                    timer.stop();
                    popup.setVisible(false);
                }
            });
        }
    }

    private AutoSuggest() {
    }
}
