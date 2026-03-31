package com.cafe.management.repository;

import com.cafe.management.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    // Lấy tất cả hóa đơn trong ngày hôm nay (Cho Admin/Manager)
    @Query("SELECT o FROM Order o WHERE FUNCTION('DATE', o.orderDate) = CURRENT_DATE")
    List<Order> findAllToday();

    // Lấy hóa đơn của riêng nhân viên trong ngày hôm nay (Cho Staff)
    @Query("SELECT o FROM Order o WHERE o.user.id = :userId AND FUNCTION('DATE', o.orderDate) = CURRENT_DATE")
    List<Order> findByUserIdAndToday(@Param("userId") Long userId);
}