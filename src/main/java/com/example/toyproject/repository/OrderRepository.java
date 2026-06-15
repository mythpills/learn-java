package com.example.toyproject.repository;

import com.example.toyproject.model.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    // That's it! You now have findAll(), findById(), save(), and delete()
    // automatically generated for you.
    // 🔄 Change return type from List<Order> to Page<Order>
    Page<Order> findByStatus(String status, Pageable pageable);
}