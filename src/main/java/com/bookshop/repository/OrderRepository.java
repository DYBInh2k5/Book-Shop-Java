package com.bookshop.repository;

import com.bookshop.model.Order;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findAllByOrderByCreatedAtDesc();
    Optional<Order> findByIdAndAccessToken(Long id, String accessToken);
    Optional<Order> findByIdAndPhone(Long id, String phone);
    List<Order> findByCustomerAccountUsernameOrderByCreatedAtDesc(String username);

    @Query("select coalesce(sum(o.totalAmount), 0) from Order o")
    BigDecimal totalRevenue();

    @Query("select count(o) from Order o where function('date', o.createdAt) = current_date")
    long countTodayOrders();
}
