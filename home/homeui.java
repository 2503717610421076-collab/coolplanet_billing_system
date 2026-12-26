package home;

import java.awt.*;
import javax.swing.*;
import java.awt.event.*;
import java.sql.SQLException;

import bill.newbillui;
import bill.openbillui;
import bill.updatebillui;
import bill.deletebillui;

import customer.newcustomerui;
import customer.listcustomerui;
import customer.updatecustomerui;
import customer.deletecustomerui;

import item.newitemui;
import item.searchitemui;
import item.updateitemui;
import item.deleteitemui;

public class homeui implements ActionListener{

    JMenuBar mb;
    JMenu bill, customer, item, exit;
    JMenuItem newbill, openbill, deletebill,updatebill, newcustomer, listcustomers, updatecustomer, deletecustomer, newitem, searchitems, updateitem, deleteitem, exitapp;

    protected homeui() {
        JFrame frame = new JFrame("Cool Planet");
        ImageIcon icon = new ImageIcon(AppResources.getFile("images/logo.jpg").getAbsolutePath());
        JLabel bg = new JLabel();
        JLabel title = new JLabel("Billing System");
        {
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setIconImage(icon.getImage());
        }

        {
            title.setFont(new Font("Arial", Font.BOLD, 30));
            title.setForeground(Color.darkGray);
            title.setHorizontalAlignment(JLabel.CENTER);
            title.setVerticalAlignment(JLabel.NORTH);
        }

        {
            bg.setIcon(icon);
            bg.setHorizontalAlignment(JLabel.CENTER);
            bg.setVerticalAlignment(JLabel.CENTER);
            bg.setLayout(new BorderLayout());
        }

        {
            ImageIcon billicon = new ImageIcon(AppResources.getFile("images/bill.png").getAbsolutePath());
            Image img1 = billicon.getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH);

            ImageIcon customericon = new ImageIcon(AppResources.getFile("images/customer.png").getAbsolutePath());
            Image img2 = customericon.getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH);

            ImageIcon itemicon = new ImageIcon(AppResources.getFile("images/item.png").getAbsolutePath());
            Image img3 = itemicon.getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH);

            ImageIcon exiticon = new ImageIcon(AppResources.getFile("images/exit.png").getAbsolutePath());
            Image img4 = exiticon.getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH);

            mb = new JMenuBar();
            bill = new JMenu("Bill");
            customer = new JMenu("Customer");
            item = new JMenu("Item");
            exit = new JMenu("Exit");
            bill.setIcon(new ImageIcon(img1));
            customer.setIcon(new ImageIcon(img2));
            item.setIcon(new ImageIcon(img3));
            exit.setIcon(new ImageIcon(img4));

            newbill = new JMenuItem("New Bill");
            openbill = new JMenuItem("Open Bill");
            deletebill = new JMenuItem("Delete Bill");
            updatebill = new JMenuItem("Update Bill");
            newcustomer = new JMenuItem("New Customer");
            listcustomers = new JMenuItem("List Customers");
            updatecustomer = new JMenuItem("Update Customer");
            deletecustomer = new JMenuItem("Delete Customer");
            newitem = new JMenuItem("New Item");
            searchitems = new JMenuItem("Search Items");
            updateitem = new JMenuItem("Update Item");
            deleteitem = new JMenuItem("Delete Item");
            exitapp = new JMenuItem("Exit");

            exitapp.addActionListener(this);

            bill.add(newbill);
            bill.add(openbill);
            bill.add(updatebill);
            bill.add(deletebill);
            customer.add(newcustomer);
            customer.add(listcustomers);
            customer.add(updatecustomer);
            customer.add(deletecustomer);
            item.add(newitem);
            item.add(searchitems);
            item.add(updateitem);
            item.add(deleteitem);
            exit.add(exitapp);

            newbill.setMnemonic(KeyEvent.VK_N);
            openbill.setMnemonic(KeyEvent.VK_O);
            updatebill.setMnemonic(KeyEvent.VK_U);
            deletebill.setMnemonic(KeyEvent.VK_D);
            newcustomer.setMnemonic(KeyEvent.VK_N);
            listcustomers.setMnemonic(KeyEvent.VK_L);
            updatecustomer.setMnemonic(KeyEvent.VK_E);
            deletecustomer.setMnemonic(KeyEvent.VK_D);
            newitem.setMnemonic(KeyEvent.VK_M);
            searchitems.setMnemonic(KeyEvent.VK_S);
            updateitem.setMnemonic(KeyEvent.VK_U);
            deleteitem.setMnemonic(KeyEvent.VK_D);

            bill.setMnemonic(KeyEvent.VK_B);
            customer.setMnemonic(KeyEvent.VK_C);
            item.setMnemonic(KeyEvent.VK_I);
            exit.setMnemonic(KeyEvent.VK_E);

            newbill.addActionListener(this);
            openbill.addActionListener(this);
            deletebill.addActionListener(this);
            updatebill.addActionListener(this);

            newcustomer.addActionListener(this);
            listcustomers.addActionListener(this);
            deletecustomer.addActionListener(this);
            updatecustomer.addActionListener(this);

            newitem.addActionListener(this);
            searchitems.addActionListener(this);
            updateitem.addActionListener(this);
            deleteitem.addActionListener(this);

            mb.add(bill);
            mb.add(customer);
            mb.add(item);
            mb.add(exit);
        }

        frame.setJMenuBar(mb);
        frame.setSize(1000, 700);
        frame.setMinimumSize(new Dimension(950, 650));
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.add(bg, BorderLayout.CENTER);
        frame.add(title, BorderLayout.NORTH);
        frame.addWindowStateListener(e -> {
            if ((e.getNewState() & Frame.ICONIFIED) == 0) {
                SwingUtilities.invokeLater(() -> {
                    frame.getContentPane().revalidate();
                    frame.getContentPane().repaint();
                });
            }
        });
        frame.setVisible(true);

    }
    

    public void actionPerformed (ActionEvent e)
    {

        //bill menu actions
        if(e.getSource()==newbill)
        {
            newbillui ui = new newbillui();
        }

        if(e.getSource()==openbill)
        {
            openbillui ui = new openbillui();
        }

        if(e.getSource()==deletebill)
        {
            deletebillui ui = new deletebillui();
        }

        if(e.getSource()==updatebill)
        {
            updatebillui ui = new updatebillui();
        }


        //customer menu actions
        if(e.getSource()==newcustomer)
        {
            newcustomerui ui = new newcustomerui();
        }

        if(e.getSource()==listcustomers)
        {
            try {
                listcustomerui ui = new listcustomerui();
            } catch (SQLException e1) {
                JOptionPane.showMessageDialog(null, "Error opening customer list: " + e1.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }

        if(e.getSource()==updatecustomer)
        {
            try {
                updatecustomerui ui = new updatecustomerui();
            } catch (SQLException e1) {
                JOptionPane.showMessageDialog(null, "Error opening customer update: " + e1.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }

        if(e.getSource()==deletecustomer)
        {
            try {
                deletecustomerui ui = new deletecustomerui();
            } catch (SQLException e1) {
                JOptionPane.showMessageDialog(null, "Error opening customer delete: " + e1.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }

        //item menu actions
        if(e.getSource()==newitem)
        {
            newitemui ui = new newitemui();
        }

        if(e.getSource()==searchitems)
        {
            searchitemui ui = new searchitemui();
        }

        if(e.getSource()==updateitem)
        {
            updateitemui ui = new updateitemui();
        }

        if(e.getSource()==deleteitem)
        {
            deleteitemui ui = new deleteitemui();
        }


        //exit menu actions
        if(e.getSource()==exitapp)
        {
            System.exit(0);
        }

    }
}

