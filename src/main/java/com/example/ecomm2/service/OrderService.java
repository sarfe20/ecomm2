package com.example.ecomm2.service;

import com.example.ecomm2.dto.OrderDTO;
import com.example.ecomm2.dto.OrderItemDTO;
import com.example.ecomm2.model.OrderItem;
import com.example.ecomm2.model.Orders;
import com.example.ecomm2.model.Product;
import com.example.ecomm2.model.User;
import com.example.ecomm2.repo.OrderRepository;
import com.example.ecomm2.repo.ProductRepository;
import com.example.ecomm2.repo.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional
public class OrderService {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    @Autowired
    public OrderService(UserRepository userRepository, ProductRepository productRepository,
                        OrderRepository orderRepository) {
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
    }

    /**
     * Places a new order for a user
     * @param userId The ID of the user placing the order
     * @param productQuantities Map of product IDs to quantities
     * @param totalAmount The total amount of the order
     * @return OrderDTO containing order details
     * @throws RuntimeException if user or product not found
     */
    public OrderDTO placeOrder(Long userId, Map<Long, Integer> productQuantities, double totalAmount) {
        // Validate user exists
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));

        // Create new order
        Orders order = new Orders();
        order.setUser(user);
        order.setOrderDate(new Date());
        order.setStatus("PENDING"); // Use consistent status naming
        order.setTotalAmount(totalAmount);

        // Process order items
        List<OrderItem> orderItems = productQuantities.entrySet().stream()
                .map(entry -> createOrderItem(entry.getKey(), entry.getValue(), order))
                .collect(Collectors.toList());

        order.setOrderItems(orderItems);

        // Save order and return DTO
        Orders savedOrder = orderRepository.save(order);
        return convertToDTO(savedOrder);
    }

    /**
     * Creates an OrderItem for a product
     */
    private OrderItem createOrderItem(Long productId, Integer quantity, Orders order) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found with ID: " + productId));

        // Check stock availability (you can add this logic later)
        if (quantity <= 0) {
            throw new RuntimeException("Invalid quantity for product: " + productId);
        }

        OrderItem orderItem = new OrderItem();
        orderItem.setOrder(order);
        orderItem.setProduct(product);
        orderItem.setQuantity(quantity);

        return orderItem;
    }

    /**
     * Retrieves all orders (admin only)
     */
    public List<OrderDTO> getAllOrders() {
        List<Orders> orders = orderRepository.findAllOrdersWithUsers();
        return orders.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves orders for a specific user
     */
    public List<OrderDTO> getOrderByUser(Long userId) {
        // Validate user exists
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));

        List<Orders> ordersList = orderRepository.findByUser(user);
        return ordersList.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Converts Orders entity to OrderDTO
     */
    private OrderDTO convertToDTO(Orders order) {
        List<OrderItemDTO> items = order.getOrderItems().stream()
                .map(item -> new OrderItemDTO(
                        item.getProduct().getName(),
                        item.getProduct().getPrice(),
                        item.getQuantity()))
                .collect(Collectors.toList());

        String userName = (order.getUser() != null) ? order.getUser().getName() : "Unknown";
        String email = (order.getUser() != null) ? order.getUser().getEmail() : "Unknown";

        return new OrderDTO(
                order.getId(),
                order.getTotalAmount(),
                order.getStatus(),
                order.getOrderDate(),
                userName,
                email,
                items
        );
    }

    /**
     * Updates order status
     */
    public OrderDTO updateOrderStatus(Long orderId, String status) {
        Orders order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found with ID: " + orderId));

        order.setStatus(status);
        Orders updatedOrder = orderRepository.save(order);

        return convertToDTO(updatedOrder);
    }
}