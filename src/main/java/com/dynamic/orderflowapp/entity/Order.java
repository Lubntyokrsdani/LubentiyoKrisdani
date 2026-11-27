
package com.dynamic.orderflowapp.entity;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Order {

    private int id;
    private String orderNumber;
    private String customerName;
    private Timestamp orderDate;
    private BigDecimal totalAmount;
    private String status;

    // =====================================
    // CONSTRUCTOR
    // =====================================

    public Order() {
    }

    public Order(
            int id,
            String orderNumber,
            String customerName,
            Timestamp orderDate,
            BigDecimal totalAmount,
            String status
    ) {
        this.id = id;
        this.orderNumber = orderNumber;
        this.customerName = customerName;
        this.orderDate = orderDate;
        this.totalAmount = totalAmount;
        this.status = status;
    }

    // =====================================
    // GETTER & SETTER
    // =====================================

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public Timestamp getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(Timestamp orderDate) {
        this.orderDate = orderDate;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
