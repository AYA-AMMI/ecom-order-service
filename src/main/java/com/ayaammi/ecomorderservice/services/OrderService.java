package com.ayaammi.ecomorderservice.services;

import com.ayaammi.ecomorderservice.config.RabbitMQConfig;
import com.ayaammi.ecomorderservice.dto.Inventory;
import com.ayaammi.ecomorderservice.dto.OrderRequest;
import com.ayaammi.ecomorderservice.dto.OrderResponse;
import com.ayaammi.ecomorderservice.event.OrderPlacedEvent;
import com.ayaammi.ecomorderservice.model.Order;
import com.ayaammi.ecomorderservice.model.OrderStatus;
import com.ayaammi.ecomorderservice.repository.OrderRepository;
import org.springframework.amqp.rabbitmq.client.RabbitAmqpTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class OrderService {

    private final RestClient restClient;
    private final OrderRepository orderRepository;
    private final RabbitAmqpTemplate rabbitAmqpTemplate;

    public OrderService(
            RestClient restClient,
            OrderRepository orderRepository,
            RabbitAmqpTemplate rabbitAmqpTemplate) {
        this.restClient = restClient;
        this.orderRepository = orderRepository;
        this.rabbitAmqpTemplate = rabbitAmqpTemplate;
    }

    public OrderResponse placeOrder(OrderRequest orderRequest) {
        ResponseEntity<Inventory> entity = restClient.get()
                .uri("/inventory/{skuCode}", orderRequest.skuCode())
                .retrieve()
                .toEntity(Inventory.class);

        Inventory inventory = entity.getBody();
        OrderStatus status;
        String message;

        if (inventory != null && inventory.getQuantity() >= orderRequest.quantity()) {
            status = OrderStatus.PLACED;
            message = "order placed Successfully";
        } else {
            status = OrderStatus.REJECTED;
            message = "Product Out Of Stock";
        }

        Order order = new Order(
                "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(),
                orderRequest.skuCode(),
                orderRequest.quantity(),
                status,
                LocalDateTime.now()
        );
        Order savedOrder = orderRepository.save(order);

        if (status == OrderStatus.PLACED) {
            rabbitAmqpTemplate.convertAndSend(
                    RabbitMQConfig.ORDER_EVENTS_EXCHANGE,
                    RabbitMQConfig.ORDER_PLACED_ROUTING_KEY,
                    new OrderPlacedEvent(
                            savedOrder.getOrderNumber(),
                            savedOrder.getSkuCode(),
                            savedOrder.getQuantity(),
                            savedOrder.getCreatedAt()
                    )
            );
        }

        return new OrderResponse(
                savedOrder.getOrderNumber(),
                savedOrder.getSkuCode(),
                savedOrder.getQuantity(),
                savedOrder.getStatus(),
                savedOrder.getCreatedAt(),
                message
        );
    }
}
