
package com.dynamic.orderflowapp.view.dialog;

import com.dynamic.orderflowapp.config.SpringContext;
import com.dynamic.orderflowapp.dao.OrderDAO;
import com.dynamic.orderflowapp.dao.ProductDAO;
import com.dynamic.orderflowapp.entity.Order;
import com.dynamic.orderflowapp.entity.OrderDetail;
import com.dynamic.orderflowapp.entity.Product;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;


import java.awt.*;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class AddOrderDialog extends JDialog {

    private JTextField txtOrderNumber;
    private JTextField txtCustomerName;
    private JTextField txtOrderDate;

    private JComboBox<Product> cmbProduct;

    private JLabel lblPrice;
    private JLabel lblStock;
    private JLabel lblTotal;

    private JSpinner spnQuantity;

    private JTable tblOrderItems;
    private DefaultTableModel tableModel;

    private JButton btnAddProduct;
    private JButton btnSave;

    private final Runnable onSuccess;

    private final List<OrderDetail> orderDetails =
            new ArrayList<>();

    private final ProductDAO productDAO;

    public AddOrderDialog(JFrame parent, Runnable onSuccess) {

        super(parent, "Add New Order", true);

        this.onSuccess = onSuccess;

        this.productDAO = SpringContext.getBean(ProductDAO.class);

        initComponents();
        generateOrderNumber();
        loadProducts();

        setSize(850, 650);
        setLocationRelativeTo(parent);
        setResizable(false);
    }

    // =========================================
    // INITIALIZE COMPONENTS
    // =========================================

    private void initComponents() {

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));

        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(20, 25, 20, 25)
        );

        // HEADER
        JLabel title = new JLabel("Create New Order");

        title.setFont(
                new Font("Segoe UI", Font.BOLD, 22)
        );

        JLabel subtitle = new JLabel(
                "Enter customer information and select products."
        );

        subtitle.setForeground(Color.GRAY);

        JPanel headerPanel = new JPanel(new GridLayout(2, 1, 0, 5));

        headerPanel.add(title);
        headerPanel.add(subtitle);

        // ORDER INFORMATION
        JPanel orderInfoPanel = new JPanel(new GridBagLayout());

        orderInfoPanel.setBorder(
                BorderFactory.createTitledBorder("Order Information")
        );

        txtOrderNumber = new JTextField();
        txtOrderNumber.setEditable(false);

        txtOrderDate = new JTextField(
                LocalDate.now().format(
                        DateTimeFormatter.ISO_LOCAL_DATE
                )
        );

        txtOrderDate.setEditable(false);

        txtCustomerName = new JTextField();

        addFormRow(
                orderInfoPanel, 0,
                "Order Number", txtOrderNumber
        );

        addFormRow(
                orderInfoPanel, 1,
                "Order Date", txtOrderDate
        );

        addFormRow(
                orderInfoPanel, 2,
                "Customer Name", txtCustomerName
        );

        // PRODUCT SELECTION
        JPanel productPanel = new JPanel(new GridBagLayout());

        productPanel.setBorder(
                BorderFactory.createTitledBorder("Product Selection")
        );

        cmbProduct = new JComboBox<>();

        cmbProduct.setRenderer(new DefaultListCellRenderer() {

            @Override
            public Component getListCellRendererComponent(
                    JList<?> list,
                    Object value,
                    int index,
                    boolean isSelected,
                    boolean cellHasFocus
            ) {

                super.getListCellRendererComponent(
                        list, value, index,
                        isSelected, cellHasFocus
                );

                if (value instanceof Product) {

                    Product product = (Product) value;

                    setText(
                            product.getProductCode()
                            + " - "
                            + product.getProductName()
                    );
                }

                return this;
            }
        });

        lblPrice = new JLabel("Rp 0");
        lblStock = new JLabel("0");

        spnQuantity = new JSpinner(
                new SpinnerNumberModel(1, 1, 999999, 1)
        );

        btnAddProduct = new JButton("Add Product");

        btnAddProduct.addActionListener(
                e -> addProductToOrder()
        );

        cmbProduct.addActionListener(
                e -> updateProductInformation()
        );

        addProductRow(productPanel, 0, "Product", cmbProduct);
        addProductRow(productPanel, 1, "Price", lblPrice);
        addProductRow(productPanel, 2, "Available Stock", lblStock);
        addProductRow(productPanel, 3, "Quantity", spnQuantity);
        addProductRow(productPanel, 4, "", btnAddProduct);

        // TOP SECTION
        JPanel topPanel = new JPanel(new BorderLayout(0, 12));

        topPanel.add(orderInfoPanel, BorderLayout.NORTH);
        topPanel.add(productPanel, BorderLayout.CENTER);

        // ORDER ITEMS TABLE
        String[] columns = {
            "Product ID",
            "Product Code",
            "Product Name",
            "Price",
            "Quantity",
            "Subtotal"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblOrderItems = new JTable(tableModel);

        tblOrderItems.setRowHeight(28);
        tblOrderItems.setFont(
                new Font("Segoe UI", Font.PLAIN, 12)
        );

        tblOrderItems.getTableHeader().setFont(
                new Font("Segoe UI", Font.BOLD, 12)
        );

        // Hide Product ID column
        tblOrderItems.removeColumn(
                tblOrderItems.getColumnModel().getColumn(0)
        );

        JScrollPane scrollPane = new JScrollPane(tblOrderItems);

        JPanel tablePanel = new JPanel(new BorderLayout());

        tablePanel.setBorder(
                BorderFactory.createTitledBorder("Order Items")
        );

        tablePanel.add(scrollPane, BorderLayout.CENTER);

        // REMOVE BUTTON
        JButton btnRemove = new JButton("Remove Selected");

        btnRemove.addActionListener(
                e -> removeSelectedProduct()
        );

        JPanel tableButtonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        tableButtonPanel.add(btnRemove);

        tablePanel.add(tableButtonPanel, BorderLayout.SOUTH);

        // CENTER SECTION
        JPanel centerPanel = new JPanel(new BorderLayout(0, 12));

        centerPanel.add(topPanel, BorderLayout.NORTH);
        centerPanel.add(tablePanel, BorderLayout.CENTER);

        // TOTAL SECTION
        lblTotal = new JLabel("Rp 0");

        lblTotal.setFont(
                new Font("Segoe UI", Font.BOLD, 22)
        );

        lblTotal.setForeground(new Color(0, 120, 60));

        JPanel totalPanel = new JPanel(
                new BorderLayout()
        );

        totalPanel.setBorder(
                BorderFactory.createEmptyBorder(10, 0, 10, 0)
        );

        JLabel totalTitle = new JLabel("GRAND TOTAL");

        totalTitle.setFont(
                new Font("Segoe UI", Font.BOLD, 14)
        );

        totalPanel.add(totalTitle, BorderLayout.WEST);
        totalPanel.add(lblTotal, BorderLayout.EAST);

        // FOOTER
        btnSave = new JButton("Save Order");

        btnSave.setBackground(new Color(0, 110, 60));
        btnSave.setForeground(Color.WHITE);
        btnSave.setFocusPainted(false);

        JButton btnCancel = new JButton("Cancel");

        btnCancel.addActionListener(
                e -> dispose()
        );

        btnSave.addActionListener(
                e -> saveOrder()
        );

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        buttonPanel.add(btnCancel);
        buttonPanel.add(btnSave);

        JPanel footerPanel = new JPanel(new BorderLayout());

        footerPanel.add(totalPanel, BorderLayout.NORTH);
        footerPanel.add(buttonPanel, BorderLayout.SOUTH);

        // MAIN LAYOUT
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(footerPanel, BorderLayout.SOUTH);

        setContentPane(mainPanel);
    }

    // =========================================
    // FORM ROW
    // =========================================

    private void addFormRow(
            JPanel panel,
            int row,
            String label,
            JComponent field
    ) {

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.insets = new Insets(5, 8, 5, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.3;

        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.7;

        panel.add(field, gbc);
    }

    private void addProductRow(
            JPanel panel,
            int row,
            String label,
            JComponent field
    ) {

        addFormRow(panel, row, label, field);
    }

    // =========================================
    // GENERATE ORDER NUMBER
    // =========================================

    private void generateOrderNumber() {

        String number = "ORD-"
                + LocalDate.now().format(
                        DateTimeFormatter.BASIC_ISO_DATE
                )
                + "-"
                + System.currentTimeMillis() % 100000;

        txtOrderNumber.setText(number);
    }

    // =========================================
    // LOAD PRODUCTS
    // =========================================

    private void loadProducts() {

        try {

            List<Product> products =
                    productDAO.findAvailableProducts();

            cmbProduct.removeAllItems();

            for (Product product : products) {
                cmbProduct.addItem(product);
            }

            if (products.isEmpty()) {

                btnAddProduct.setEnabled(false);

                JOptionPane.showMessageDialog(
                        this,
                        "No active products with available stock."
                );

            } else {

                btnAddProduct.setEnabled(true);
                updateProductInformation();
            }

        } catch (RuntimeException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Failed to load products: " + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // =========================================
    // UPDATE PRODUCT INFORMATION
    // =========================================

    // =========================================
// UPDATE PRODUCT INFORMATION
// =========================================

private void updateProductInformation() {

    Product product = (Product) cmbProduct.getSelectedItem();

    if (product == null) {

        lblPrice.setText("Rp 0");
        lblStock.setText("0");
        btnAddProduct.setEnabled(false);

        return;
    }

    lblPrice.setText(
        "Rp " + product.getPrice().toPlainString()
    );

    // Hitung jumlah produk yang sudah dimasukkan
    int alreadyAdded = 0;

    for (OrderDetail detail : orderDetails) {

        if (detail.getProductId() == product.getId()) {

            alreadyAdded = detail.getQuantity();
            break;
        }
    }

    int remainingStock = product.getStock() - alreadyAdded;

    lblStock.setText(String.valueOf(remainingStock));

    spnQuantity.setModel(
        new SpinnerNumberModel(
            1,
            1,
            Math.max(1, remainingStock),
            1
        )
    );

    btnAddProduct.setEnabled(remainingStock > 0);
}

    // =========================================
    // ADD PRODUCT TO ORDER
    // =========================================

    private void addProductToOrder() {

        Product product =
                (Product) cmbProduct.getSelectedItem();

        if (product == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a product."
            );

            return;
        }

        int quantity = (Integer) spnQuantity.getValue();

        if (quantity <= 0) {

            JOptionPane.showMessageDialog(
                    this,
                    "Quantity must be greater than zero."
            );

            return;
        }

        // Check if product already exists in order
        for (OrderDetail detail : orderDetails) {

            if (detail.getProductId() == product.getId()) {

                int newQuantity =
                        detail.getQuantity() + quantity;

                if (newQuantity > product.getStock()) {

                    JOptionPane.showMessageDialog(
                            this,
                            "Quantity exceeds available stock."
                    );

                    return;
                }

                detail.setQuantity(newQuantity);

                detail.setSubtotal(
                        detail.getPrice().multiply(
                                BigDecimal.valueOf(newQuantity)
                        )
                );

refreshOrderTable();
updateProductInformation();
return;
            }
        }

        if (quantity > product.getStock()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Quantity exceeds available stock."
            );

            return;
        }

        OrderDetail detail = new OrderDetail();

        detail.setProductId(product.getId());
        detail.setProductCode(product.getProductCode());
        detail.setProductName(product.getProductName());
        detail.setQuantity(quantity);
        detail.setPrice(product.getPrice());

        BigDecimal subtotal = product.getPrice().multiply(
                BigDecimal.valueOf(quantity)
        );

        detail.setSubtotal(subtotal);

orderDetails.add(detail);

refreshOrderTable();
updateProductInformation();
    }

    // =========================================
    // REFRESH ORDER TABLE
    // =========================================

    private void refreshOrderTable() {

        tableModel.setRowCount(0);

        BigDecimal total = BigDecimal.ZERO;

        for (OrderDetail detail : orderDetails) {

            tableModel.addRow(new Object[]{
                detail.getProductId(),
                detail.getProductCode(),
                detail.getProductName(),
                detail.getPrice(),
                detail.getQuantity(),
                detail.getSubtotal()
            });

            total = total.add(detail.getSubtotal());
        }

        lblTotal.setText("Rp " + total.toPlainString());
    }

    // =========================================
    // REMOVE PRODUCT
    // =========================================

    private void removeSelectedProduct() {

        int selectedRow = tblOrderItems.getSelectedRow();

        if (selectedRow < 0) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a product first."
            );

            return;
        }

        // Product ID is hidden from the table
        Object productId = tableModel.getValueAt(
                tblOrderItems.convertRowIndexToModel(selectedRow),
                0
        );

        long id = ((Number) productId).longValue();

orderDetails.removeIf(
    detail -> detail.getProductId() == id
);

refreshOrderTable();
updateProductInformation();
    }

    // =========================================
    // SAVE ORDER
    // =========================================

    private void saveOrder() {

        try {

            String customerName =
                    txtCustomerName.getText().trim();

            if (customerName.isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Customer name cannot be empty."
                );

                txtCustomerName.requestFocus();
                return;
            }

            if (orderDetails.isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Please add at least one product."
                );

                return;
            }

            Order order = new Order();

            order.setOrderNumber(
                    txtOrderNumber.getText().trim()
            );

            order.setCustomerName(customerName);

            order.setOrderDate(
                    Timestamp.valueOf(
                            LocalDate.now().atStartOfDay()
                    )
            );

            // Initial status is always Pending
            order.setStatus("Pending");

            OrderDAO orderDAO =
                    SpringContext.getBean(OrderDAO.class);

            btnSave.setEnabled(false);

            boolean success = orderDAO.save(
                    order,
                    new ArrayList<>(orderDetails)
            );

            if (success) {

                JOptionPane.showMessageDialog(
                        this,
                        "Order successfully saved!\n"
                        + "Order Number: "
                        + order.getOrderNumber()
                );

                if (onSuccess != null) {
                    onSuccess.run();
                }

                dispose();

            } else {

                btnSave.setEnabled(true);

                JOptionPane.showMessageDialog(
                        this,
                        "Failed to save order."
                );
            }

        } catch (RuntimeException e) {

            btnSave.setEnabled(true);

            JOptionPane.showMessageDialog(
                    this,
                    "Failed to save order:\n"
                    + e.getMessage(),
                    "Order Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
