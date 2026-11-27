
package com.dynamic.orderflowapp.dao.impl;

import com.dynamic.orderflowapp.dao.OrderDAO;
import com.dynamic.orderflowapp.entity.Order;
import com.dynamic.orderflowapp.entity.OrderDetail;

import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Repository
public class OrderDAOImpl implements OrderDAO {

    private final DataSource dataSource;

    public OrderDAOImpl(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public List<Order> findAll() {

        List<Order> orders = new ArrayList<>();

        String sql = """
            SELECT *
            FROM orders
            ORDER BY id DESC
        """;

        try (
            Connection conn = dataSource.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()
        ) {
            while (rs.next()) {
                orders.add(mapOrder(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengambil data order", e);
        }

        return orders;
    }

    @Override
    public List<Order> search(String keyword) {

        List<Order> orders = new ArrayList<>();

        String sql = """
            SELECT *
            FROM orders
            WHERE order_number LIKE ?
               OR customer_name LIKE ?
            ORDER BY id DESC
        """;

        try (
            Connection conn = dataSource.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            String search = "%" + keyword.trim() + "%";

            ps.setString(1, search);
            ps.setString(2, search);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    orders.add(mapOrder(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Gagal mencari order", e);
        }

        return orders;
    }

    @Override
    public boolean save(Order order, List<OrderDetail> details) {

        if (details == null || details.isEmpty()) {
            throw new IllegalArgumentException(
                "Pesanan harus memiliki minimal satu produk."
            );
        }

        String checkProductSql = """
            SELECT stock, price, status
            FROM products
            WHERE id = ?
            FOR UPDATE
        """;

        String insertOrderSql = """
            INSERT INTO orders
            (order_number, customer_name, order_date, total_amount, status)
            VALUES (?, ?, ?, ?, 'Pending')
        """;

        String insertDetailSql = """
            INSERT INTO order_details
            (order_id, product_id, quantity, price, subtotal)
            VALUES (?, ?, ?, ?, ?)
        """;

        String updateStockSql = """
            UPDATE products
            SET stock = stock - ?
            WHERE id = ?
              AND stock >= ?
              AND status = 'ACTIVE'
        """;

        String insertTrackingSql = """
            INSERT INTO order_tracking
            (order_id, status, description)
            VALUES (?, 'Pending', ?)
        """;

        try (Connection conn = dataSource.getConnection()) {

            conn.setAutoCommit(false);

            try {
                BigDecimal total = BigDecimal.ZERO;

                // 1. Lock dan validasi stok setiap produk.
                for (OrderDetail detail : details) {

                    if (detail.getQuantity() <= 0) {
                        throw new IllegalArgumentException(
                            "Jumlah produk harus lebih dari nol."
                        );
                    }

                    try (PreparedStatement ps =
                            conn.prepareStatement(checkProductSql)) {

                        ps.setLong(1, detail.getProductId());

                        try (ResultSet rs = ps.executeQuery()) {

                            if (!rs.next()) {
                                throw new IllegalArgumentException(
                                    "Produk tidak ditemukan."
                                );
                            }

                            int stock = rs.getInt("stock");
                            BigDecimal price = rs.getBigDecimal("price");
                            String status = rs.getString("status");

                            if (!"ACTIVE".equalsIgnoreCase(status)) {
                                throw new IllegalArgumentException(
                                    "Produk tidak aktif."
                                );
                            }

                            if (stock < detail.getQuantity()) {
                                throw new IllegalArgumentException(
                                    "Stok produk tidak mencukupi. Stok tersedia: "
                                    + stock
                                );
                            }

                            // Gunakan harga asli dari database.
                            detail.setPrice(price);

                            BigDecimal subtotal = price.multiply(
                                BigDecimal.valueOf(detail.getQuantity())
                            );

                            detail.setSubtotal(subtotal);
                            total = total.add(subtotal);
                        }
                    }
                }

                // 2. Simpan order utama.
                try (PreparedStatement ps = conn.prepareStatement(
                        insertOrderSql,
                        Statement.RETURN_GENERATED_KEYS)) {

                    ps.setString(1, order.getOrderNumber());
                    ps.setString(2, order.getCustomerName());
                    ps.setTimestamp(3, order.getOrderDate());
                    ps.setBigDecimal(4, total);

                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {

                        if (!keys.next()) {
                            throw new SQLException(
                                "Gagal mendapatkan ID order."
                            );
                        }

                        order.setId(keys.getInt(1));
                    }
                }

                // 3. Simpan detail dan kurangi stok.
                for (OrderDetail detail : details) {

                    try (PreparedStatement ps =
                            conn.prepareStatement(insertDetailSql)) {

                        ps.setInt(1, order.getId());
                        ps.setLong(2, detail.getProductId());
                        ps.setInt(3, detail.getQuantity());
                        ps.setBigDecimal(4, detail.getPrice());
                        ps.setBigDecimal(5, detail.getSubtotal());

                        ps.executeUpdate();
                    }

                    try (PreparedStatement ps =
                            conn.prepareStatement(updateStockSql)) {

                        ps.setInt(1, detail.getQuantity());
                        ps.setLong(2, detail.getProductId());
                        ps.setInt(3, detail.getQuantity());

                        if (ps.executeUpdate() == 0) {
                            throw new SQLException(
                                "Gagal mengurangi stok produk."
                            );
                        }
                    }
                }

                // 4. Buat riwayat status awal.
                try (PreparedStatement ps =
                        conn.prepareStatement(insertTrackingSql)) {

                    ps.setInt(1, order.getId());
                    ps.setString(2, "Order berhasil dibuat.");

                    ps.executeUpdate();
                }

                // 5. Commit seluruh proses.
                conn.commit();

                order.setTotalAmount(total);
                order.setStatus("Pending");

                return true;

            } catch (Exception e) {

                conn.rollback();

                if (e instanceof RuntimeException) {
                    throw (RuntimeException) e;
                }

                throw new RuntimeException(
                    "Transaksi order gagal.", e
                );

            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                "Gagal menyimpan transaksi order.", e
            );
        }
    }

    private Order mapOrder(ResultSet rs) throws SQLException {

        Order order = new Order();

        order.setId(rs.getInt("id"));
        order.setOrderNumber(rs.getString("order_number"));
        order.setCustomerName(rs.getString("customer_name"));
        order.setOrderDate(rs.getTimestamp("order_date"));
        order.setTotalAmount(rs.getBigDecimal("total_amount"));
        order.setStatus(rs.getString("status"));

        return order;
    }
}
