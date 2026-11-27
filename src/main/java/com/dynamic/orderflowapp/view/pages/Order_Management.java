/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package com.dynamic.orderflowapp.view.pages;

import com.dynamic.orderflowapp.config.SpringContext;
import com.dynamic.orderflowapp.dao.OrderDAO;
import com.dynamic.orderflowapp.entity.Order;
import com.dynamic.orderflowapp.view.dialog.AddOrderDialog;

import java.io.InputStream;
import java.sql.Connection;
import java.util.List;
import java.awt.Desktop;
import java.awt.Font;
import java.io.File;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;

import javax.sql.DataSource;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperExportManager;

public class Order_Management extends javax.swing.JPanel {

    // =========================================
    // CONSTRUCTOR
    // =========================================

    public Order_Management() {
        initComponents();
        setupTable();
        loadOrders();

        TxtSearching.addActionListener(e -> searchOrders());
    }


    // =========================================
    // SETUP TABLE
    // =========================================

    private void setupTable() {

        DefaultTableModel model = new DefaultTableModel(
            new Object[][]{},
            new String[]{
                "ID",
                "Order Number",
                "Customer",
                "Order Date",
                "Total Amount",
                "Status"
            }
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        TabelData.setModel(model);

        TabelData.setRowHeight(30);

        TabelData.getTableHeader().setFont(
            new Font("Segoe UI", Font.BOLD, 12)
        );

        TabelData.setAutoResizeMode(
            JTable.AUTO_RESIZE_ALL_COLUMNS
        );
    }


    // =========================================
    // LOAD ORDERS
    // =========================================

    private void loadOrders() {

        try {

            OrderDAO dao = SpringContext.getBean(OrderDAO.class);

            List<Order> orders = dao.findAll();

            DefaultTableModel model =
                (DefaultTableModel) TabelData.getModel();

            model.setRowCount(0);

            SimpleDateFormat dateFormat =
                new SimpleDateFormat("dd-MM-yyyy HH:mm");

            DecimalFormat currencyFormat =
                new DecimalFormat("#,##0.00");

            for (Order o : orders) {

                String orderDate = "";

                if (o.getOrderDate() != null) {
                    orderDate = dateFormat.format(o.getOrderDate());
                }

                BigDecimal amount = o.getTotalAmount();

                String totalAmount = amount != null
                    ? currencyFormat.format(amount)
                    : "0.00";

                model.addRow(new Object[]{
                    o.getId(),
                    o.getOrderNumber(),
                    o.getCustomerName(),
                    orderDate,
                    totalAmount,
                    o.getStatus()
                });
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this,
                "Failed to load orders: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE
            );

            e.printStackTrace();
        }
    }


    // =========================================
    // SEARCH ORDERS
    // =========================================

    private void searchOrders() {

        try {

            String keyword = TxtSearching.getText().trim();

            OrderDAO dao = SpringContext.getBean(OrderDAO.class);

            List<Order> orders = dao.search(keyword);

            DefaultTableModel model =
                (DefaultTableModel) TabelData.getModel();

            model.setRowCount(0);

            SimpleDateFormat dateFormat =
                new SimpleDateFormat("dd-MM-yyyy HH:mm");

            DecimalFormat currencyFormat =
                new DecimalFormat("#,##0.00");

            for (Order o : orders) {

                String orderDate = "";

                if (o.getOrderDate() != null) {
                    orderDate = dateFormat.format(o.getOrderDate());
                }

                BigDecimal amount = o.getTotalAmount();

                String totalAmount = amount != null
                    ? currencyFormat.format(amount)
                    : "0.00";

                model.addRow(new Object[]{
                    o.getId(),
                    o.getOrderNumber(),
                    o.getCustomerName(),
                    orderDate,
                    totalAmount,
                    o.getStatus()
                });
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this,
                "Search failed: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE
            );

            e.printStackTrace();
        }
    }


    // =========================================
    // PRINT ORDER REPORT
    // =========================================

    private void cetakLaporanOrder() {

        try {

            InputStream file = getClass().getResourceAsStream(
                "/report/OrderReport.jrxml"
            );

            if (file == null) {
                throw new Exception(
                    "File OrderReport.jrxml tidak ditemukan!"
                );
            }

            DataSource dataSource =
                SpringContext.getBean(DataSource.class);

            try (InputStream reportFile = file;
                 Connection conn = dataSource.getConnection()) {

                JasperReport report =
                    JasperCompileManager.compileReport(reportFile);

                JasperPrint print = JasperFillManager.fillReport(
                    report,
                    null,
                    conn
                );

                String output = "OrderReport.pdf";

                JasperExportManager.exportReportToPdfFile(
                    print,
                    output
                );

                JOptionPane.showMessageDialog(
                    this,
                    "Laporan order berhasil diekspor!"
                );

                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().open(new File(output));
                }
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this,
                "Gagal mencetak laporan: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE
            );

            e.printStackTrace();
        }
    }
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblTitle = new javax.swing.JLabel();
        SubTitle = new javax.swing.JLabel();
        lblSubTitle = new javax.swing.JLabel();
        btnCetak = new javax.swing.JButton();
        btnTambahOrder = new javax.swing.JButton();
        PanelSearching = new javax.swing.JPanel();
        TxtSearching = new javax.swing.JTextField();
        btnSearchOrder = new javax.swing.JButton();
        ScrollPanel = new javax.swing.JScrollPane();
        TabelData = new javax.swing.JTable();

        setPreferredSize(new java.awt.Dimension(540, 412));

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblTitle.setText("Order_management");

        SubTitle.setText("Manage your order data");
        SubTitle.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));

        lblSubTitle.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblSubTitle.setText("Order List");

        btnCetak.setBackground(new java.awt.Color(0, 102, 0));
        btnCetak.setForeground(new java.awt.Color(255, 255, 255));
        btnCetak.setText("Cetak Laporan");
        btnCetak.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCetakActionPerformed(evt);
            }
        });

        btnTambahOrder.setBackground(new java.awt.Color(0, 102, 0));
        btnTambahOrder.setForeground(new java.awt.Color(255, 255, 255));
        btnTambahOrder.setText("+ Add order");
        btnTambahOrder.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTambahOrderActionPerformed(evt);
            }
        });

        PanelSearching.setBackground(new java.awt.Color(255, 255, 255));
        PanelSearching.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        TxtSearching.setBorder(null);

        javax.swing.GroupLayout PanelSearchingLayout = new javax.swing.GroupLayout(PanelSearching);
        PanelSearching.setLayout(PanelSearchingLayout);
        PanelSearchingLayout.setHorizontalGroup(
            PanelSearchingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, PanelSearchingLayout.createSequentialGroup()
                .addGap(0, 25, Short.MAX_VALUE)
                .addComponent(TxtSearching, javax.swing.GroupLayout.PREFERRED_SIZE, 359, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        PanelSearchingLayout.setVerticalGroup(
            PanelSearchingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(TxtSearching, javax.swing.GroupLayout.DEFAULT_SIZE, 28, Short.MAX_VALUE)
        );

        btnSearchOrder.setBackground(new java.awt.Color(51, 51, 51));
        btnSearchOrder.setForeground(new java.awt.Color(255, 255, 255));
        btnSearchOrder.setText("Search");
        btnSearchOrder.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSearchOrderActionPerformed(evt);
            }
        });

        TabelData.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        ScrollPanel.setViewportView(TabelData);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addComponent(lblSubTitle, javax.swing.GroupLayout.PREFERRED_SIZE, 103, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnCetak)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnTambahOrder))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblTitle, javax.swing.GroupLayout.PREFERRED_SIZE, 154, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(SubTitle, javax.swing.GroupLayout.PREFERRED_SIZE, 226, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(PanelSearching, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(btnSearchOrder)))
                        .addGap(0, 58, Short.MAX_VALUE))
                    .addComponent(ScrollPanel))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblTitle)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(SubTitle)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblSubTitle)
                    .addComponent(btnTambahOrder)
                    .addComponent(btnCetak))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(btnSearchOrder)
                    .addComponent(PanelSearching, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(ScrollPanel, javax.swing.GroupLayout.DEFAULT_SIZE, 279, Short.MAX_VALUE)
                .addContainerGap())
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnCetakActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCetakActionPerformed
        cetakLaporanOrder();
    }//GEN-LAST:event_btnCetakActionPerformed

    private void btnTambahOrderActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTambahOrderActionPerformed
                JFrame parent = (JFrame)
            SwingUtilities.getWindowAncestor(this);

        AddOrderDialog dialog = new AddOrderDialog(
            parent,
            this::loadOrders
        );

        dialog.setVisible(true);
    }//GEN-LAST:event_btnTambahOrderActionPerformed

    private void btnSearchOrderActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearchOrderActionPerformed
           searchOrders();
    }//GEN-LAST:event_btnSearchOrderActionPerformed

    // =========================================
    // NETBEANS GUI BUILDER
    // =========================================

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel PanelSearching;
    private javax.swing.JScrollPane ScrollPanel;
    private javax.swing.JLabel SubTitle;
    private javax.swing.JTable TabelData;
    private javax.swing.JTextField TxtSearching;
    private javax.swing.JButton btnCetak;
    private javax.swing.JButton btnSearchOrder;
    private javax.swing.JButton btnTambahOrder;
    private javax.swing.JLabel lblSubTitle;
    private javax.swing.JLabel lblTitle;
    // End of variables declaration//GEN-END:variables
}
