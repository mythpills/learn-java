package com.example.toyproject.controller;

import com.example.toyproject.model.Order;
import com.example.toyproject.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    // Spring automatically injects the service here via constructor injection
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // 1. POST: Create a brand-new order
    @PostMapping
    public ResponseEntity<Order> createOrder(@RequestParam String productName, @RequestParam BigDecimal price) {
        Order savedOrder = orderService.createNewOrder(productName, price);
        return ResponseEntity.ok(savedOrder);
    }

    // 2. GET: Retrieve a specific order by its Database ID
    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrderById(@PathVariable Long id) {
        Order order = orderService.getOrderDetails(id);
        return ResponseEntity.ok(order);
    }

    // 3. PUT: Update an existing order's status
    @PutMapping("/{id}")
    public ResponseEntity<Order> updateOrderStatus(@PathVariable Long id, @RequestParam String status) {
        // 1. Fetch the managed entity from the DB
        Order orderToUpdate = orderService.getOrderDetails(id);

        // 2. Change the status value
        orderToUpdate.setStatus(status);

        // 3. Push the change back down through the service layer into Oracle
        Order updatedOrder = orderService.updateOrder(orderToUpdate);

        return ResponseEntity.ok(updatedOrder);
    }

    // 4. DELETE: Wipe an order out completely
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(@PathVariable Long id) {
        orderService.deleteOrderById(id);
        return ResponseEntity.noContent().build(); // Returns a clean HTTP 204 No Content
    }

    // 5. GET: Retrieve all orders inside the table
    @GetMapping
    public ResponseEntity<java.util.List<Order>> getAllOrders() {
        java.util.List<Order> orders = orderService.getAllOrders();
        return ResponseEntity.ok(orders);
    }
}