
package com.dynamic.orderflowapp.view.pages;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class Report_Analytics extends JPanel {

    private JLabel lblTotalOrders;
    private JLabel lblRevenue;
    private JLabel lblPending;
    private JLabel lblCompleted;

    public Report_Analytics() {

        initComponents();

    }

    private void initComponents() {

        setLayout(new BorderLayout(15, 20));

        setBackground(new Color(245, 247, 250));

        setBorder(
            new EmptyBorder(25, 25, 25, 25)
        );

        // =====================================
        // HEADER
        // =====================================

        JLabel lblTitle = new JLabel("Report Analytics");

        lblTitle.setFont(
            new Font("Segoe UI", Font.BOLD, 24)
        );

        JLabel lblSubtitle = new JLabel(
            "Monitor order performance and business statistics."
        );

        lblSubtitle.setFont(
            new Font("Segoe UI", Font.PLAIN, 13)
        );

        lblSubtitle.setForeground(Color.GRAY);

        JPanel headerPanel = new JPanel(
            new GridLayout(2, 1, 0, 5)
        );

        headerPanel.setOpaque(false);

        headerPanel.add(lblTitle);
        headerPanel.add(lblSubtitle);

        add(headerPanel, BorderLayout.NORTH);

        // =====================================
        // ANALYTICS CARDS
        // =====================================

        JPanel cardPanel = new JPanel(
            new GridLayout(1, 4, 15, 15)
        );

        cardPanel.setOpaque(false);

        lblTotalOrders = new JLabel("0");
        lblRevenue = new JLabel("Rp 0");
        lblPending = new JLabel("0");
        lblCompleted = new JLabel("0");

        cardPanel.add(
            createCard("Total Orders", lblTotalOrders)
        );

        cardPanel.add(
            createCard("Total Revenue", lblRevenue)
        );

        cardPanel.add(
            createCard("Pending Orders", lblPending)
        );

        cardPanel.add(
            createCard("Completed Orders", lblCompleted)
        );

        JPanel contentPanel = new JPanel(
            new BorderLayout()
        );

        contentPanel.setOpaque(false);

        contentPanel.add(
            cardPanel,
            BorderLayout.NORTH
        );

        // =====================================
        // MAIN CONTENT
        // =====================================

        add(
            contentPanel,
            BorderLayout.CENTER
        );

    }

    // =====================================
    // CREATE ANALYTICS CARD
    // =====================================

    private JPanel createCard(
        String title,
        JLabel value
    ) {

        JPanel card = new JPanel(
            new BorderLayout(5, 15)
        );

        card.setBackground(Color.WHITE);

        card.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(225, 230, 235)
                ),
                new EmptyBorder(20, 20, 20, 20)
            )
        );

        JLabel lblTitle = new JLabel(title);

        lblTitle.setFont(
            new Font("Segoe UI", Font.PLAIN, 13)
        );

        lblTitle.setForeground(Color.GRAY);

        value.setFont(
            new Font("Segoe UI", Font.BOLD, 24)
        );

        value.setForeground(
            new Color(25, 63, 53)
        );

        card.add(
            lblTitle,
            BorderLayout.NORTH
        );

        card.add(
            value,
            BorderLayout.CENTER
        );

        return card;

    }

}
