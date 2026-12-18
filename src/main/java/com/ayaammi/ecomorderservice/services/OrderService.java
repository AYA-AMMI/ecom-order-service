package com.ayaammi.ecomorderservice.services;

import com.ayaammi.ecomorderservice.dto.Inventory;
import com.ayaammi.ecomorderservice.dto.OrderRequest;
import com.ayaammi.ecomorderservice.dto.OrderResponse;
import com.ayaammi.ecomorderservice.model.Order;
import com.ayaammi.ecomorderservice.model.OrderStatus;
import com.ayaammi.ecomorderservice.repository.OrderRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.LocalDateTime;
import java.util.UUID;


@Service
public class OrderService {


    private final RestClient restClient;
    private final OrderRepository orderRepository;

    public OrderService(RestClient restClient, OrderRepository orderRepository) {

        this.restClient = restClient;
        this.orderRepository = orderRepository;
    }

    public OrderResponse placeOrder(OrderRequest orderRequest){
        //appelé le service invetory pour verifier le stock

        ResponseEntity<Inventory> entity = restClient.get().
                uri("http://localhost:8081/inventory/{productId}",orderRequest.productId())
                .retrieve()
                .toEntity(Inventory.class);

        Inventory inventory = entity.getBody();
        OrderStatus status;
        String message;

        if(inventory != null && inventory.getQuantity() >= orderRequest.quantity()){
            updateInventory(inventory,orderRequest.quantity());
            status = OrderStatus.PLACED;
            message = "order placed Successfully";
        }else{
            status = OrderStatus.REJECTED;
            message= "Product Out Of Stock";
        }

        // Enregistrer la commande en base (PLACED ou REJECTED)
        Order order = new Order(
                "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(),
                orderRequest.productId(),
                orderRequest.quantity(),
                status,
                LocalDateTime.now()
        );
        Order savedOrder = orderRepository.save(order);

        // Retourner le DTO de réponse
        return new OrderResponse(
                savedOrder.getOrderNumber(),
                savedOrder.getProductId(),
                savedOrder.getQuantity(),
                savedOrder.getStatus(),
                savedOrder.getCreatedAt(),
                message
        );

    }

    private void updateInventory(Inventory inventory, int orderedQuantity) {
        inventory.setQuantity(inventory.getQuantity() - orderedQuantity);
        restClient.post()
                .uri("http://localhost:8081/inventory")
                .body(inventory)
                .retrieve()
                .toBodilessEntity();
    }
}
