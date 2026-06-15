package com.example.toyproject.service;

import com.example.toyproject.client.TaxClient;
import com.example.toyproject.model.Order;
import com.example.toyproject.repository.OrderRepository;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import org.springframework.cache.annotation.Cacheable;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final TaxClient taxClient; // ➕ GIVE CHIEF THE PIGEON

    public OrderService(OrderRepository orderRepository, TaxClient taxClient) {
        this.orderRepository = orderRepository;
        this.taxClient = taxClient;
    }

    @Cacheable(value = "ordersCache", key = "#id") // ➕ CACHE GUARD!
    public Order getOrderDetails(Long id) {
        // 1. Grab from Oracle
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found!"));

        // 2. ENRICH TIME! Talk to other tribe across network river
        try {
            if ("PROCESSED".equals(order.getStatus())) {
                return order; // 🚀 Instant return! No pigeon needed!
            }else{
                // 1. Make string question: "99.99*0.20" (20% tax)
                String mathQuestion = order.getPrice().toString() + "*0.20";

                // 2. Fly pigeon to real internet!
                String taxAmountText = taxClient.getTaxRate(mathQuestion);

                // 3. Turn text answer back into big number rock
                java.math.BigDecimal taxAmount = new java.math.BigDecimal(taxAmountText.trim());
                java.math.BigDecimal finalPrice = order.getPrice().add(taxAmount);

                // 4. Smash into order!
                order.setPrice(finalPrice);
                order.setStatus(order.getStatus() + " (REAL TAX ENRICHED!)");
            }


        } catch (Exception e) {
            System.out.println("!!! Pigeon lost: " + e.getMessage());
            order.setStatus(order.getStatus() + " (PIGEON DIED)");
        }

        return order;
    }

    public Order createNewOrder(String productName, BigDecimal price) {
        System.out.println(">>> Creating new order for: " + productName + " at price: " + price);
        Order newOrder = new Order();
        newOrder.setProductName(productName);

        newOrder.setPrice(price); // 👈 Now it uses whatever number you send it!

        newOrder.setStatus("PENDING");
        return orderRepository.save(newOrder);
    }

    // ➕ ADD THIS METHOD FOR PUT: Saves modifications back to the DB
    public Order updateOrder(Order order) {
        System.out.println(">>> Updating order ID: " + order.getId());
        return orderRepository.save(order);
    }

    // ➕ ADD THIS METHOD FOR DELETE: Drops the row completely
    public void deleteOrderById(Long id) {
        System.out.println(">>> Deleting order ID: " + id);
        // Check if it exists first to prevent ugly unhandled empty errors
        if (!orderRepository.existsById(id)) {
            throw new RuntimeException("Cannot delete! Order not found in DB.");
        }
        orderRepository.deleteById(id);
    }

    // ➕ Fetches every single row inside the orders table
    public java.util.List<Order> getAllOrders() {
        System.out.println("--- Querying physical Oracle DB for ALL records ---");
        return orderRepository.findAll();
    }
}