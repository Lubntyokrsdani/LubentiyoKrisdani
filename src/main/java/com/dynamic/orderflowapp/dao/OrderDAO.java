
package com.dynamic.orderflowapp.dao;

import com.dynamic.orderflowapp.entity.Order;
import com.dynamic.orderflowapp.entity.OrderDetail;

import java.util.List;

public interface OrderDAO {

    List<Order> findAll();

    List<Order> search(String keyword);

    boolean save(Order order, List<OrderDetail> details);
}
