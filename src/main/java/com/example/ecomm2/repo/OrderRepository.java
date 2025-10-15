package com.example.ecomm2.repo;

import com.example.ecomm2.model.Orders;
import com.example.ecomm2.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Orders, Long> {

    // Fetch all orders with user and items to avoid N+1
    @Query("SELECT DISTINCT o FROM Orders o " +
            "JOIN FETCH o.user u " +
            "LEFT JOIN FETCH o.orderItems items " +
            "LEFT JOIN FETCH items.product")
    List<Orders> findAllOrdersWithUsers();

    // specific user ke liye order
    List<Orders> findByUser(User user);

    @Query("SELECT DISTINCT o FROM Orders o JOIN FETCH o.user u WHERE u.id = :userId")
    List<Orders> findByUserId(@Param("userId") Long userId);

    // orders status ke hisaab se
    List<Orders> findByStatus(String status);

    @Query("SELECT o FROM Orders o WHERE o.user.id = :userId AND o.status = :status")
    List<Orders> findByUserIdAndStatus(@Param("userId") Long userId, @Param("status") String status);

    @Query("SELECT o FROM Orders o " +
            "LEFT JOIN FETCH o.orderItems items " +
            "LEFT JOIN FETCH items.product " +
            "WHERE o.id = :orderId")
    Optional<Orders> findByIdWithOrderItems(@Param("orderId") Long orderId);
}
