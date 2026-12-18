package com.ayaammi.ecomorderservice.repository;

import com.ayaammi.ecomorderservice.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;



public interface OrderRepository extends JpaRepository<Order, Long> {
}
