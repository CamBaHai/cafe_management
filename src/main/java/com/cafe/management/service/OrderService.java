package com.cafe.management.service;

import com.cafe.management.model.Order;
import com.cafe.management.model.OrderDetail;
import com.cafe.management.model.User; // Cần thiết để sửa lỗi symbol
import com.cafe.management.model.Role;
import com.cafe.management.repository.OrderDetailRepository;
import com.cafe.management.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class OrderService {
    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderDetailRepository orderDetailRepository;

    @Transactional
    public void placeOrder(Order order, List<OrderDetail> details) {
        Order savedOrder = orderRepository.save(order);
        for (OrderDetail detail : details) {
            detail.setOrder(savedOrder);
            orderDetailRepository.save(detail);
        }
    }

    // Hàm mới thay thế getOrdersToday để phân quyền
    public List<Order> getRevenue(User currentUser) {
        // Nếu là ADMIN/MANAGER: Lấy tất cả hóa đơn có ngày là hôm nay
        if (currentUser.getRole() == Role.ADMIN || currentUser.getRole() == Role.MANAGER) {
            return orderRepository.findAllToday();
        }
        // Nếu là STAFF: Lấy hóa đơn của chính mình có ngày là hôm nay
        return orderRepository.findByUserIdAndToday(currentUser.getId());
    }
}