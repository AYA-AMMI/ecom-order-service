package com.ayaammi.ecomorderservice.services;

import com.ayaammi.ecomorderservice.client.InventoryClient;
import com.ayaammi.ecomorderservice.config.RabbitMQConfig;
import com.ayaammi.ecomorderservice.dto.Inventory;
import com.ayaammi.ecomorderservice.dto.OrderRequest;
import com.ayaammi.ecomorderservice.dto.OrderResponse;
import com.ayaammi.ecomorderservice.event.OrderPlacedEvent;
import com.ayaammi.ecomorderservice.model.Order;
import com.ayaammi.ecomorderservice.model.OrderStatus;
import com.ayaammi.ecomorderservice.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbitmq.client.RabbitAmqpTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private InventoryClient inventoryClient;

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private RabbitAmqpTemplate rabbitAmqpTemplate;

    @InjectMocks
    private OrderService orderService;

    @Test
    void shouldPlaceOrderAndPublishEventWhenStockIsSufficient() {
        // given
        OrderRequest request = new OrderRequest("CLAV-001", 3);
        when(inventoryClient.getInventoryBySku("CLAV-001")).thenReturn(new Inventory("CLAV-001", 10));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // when
        OrderResponse response = orderService.placeOrder(request);

        // then
        assertEquals(OrderStatus.PLACED, response.status());
        assertEquals("CLAV-001", response.skuCode());
        assertEquals(3, response.quantity());
        verify(orderRepository).save(any(Order.class));
        verify(rabbitAmqpTemplate).convertAndSend(
                eq(RabbitMQConfig.ORDER_EVENTS_EXCHANGE),
                eq(RabbitMQConfig.ORDER_PLACED_ROUTING_KEY),
                any(OrderPlacedEvent.class)
        );
    }

    @Test
    void shouldRejectOrderAndNotPublishEventWhenStockIsInsufficient() {
        // given
        OrderRequest request = new OrderRequest("CLAV-001", 15);
        when(inventoryClient.getInventoryBySku("CLAV-001")).thenReturn(new Inventory("CLAV-001", 2));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // when
        OrderResponse response = orderService.placeOrder(request);

        // then
        assertEquals(OrderStatus.REJECTED, response.status());
        verify(orderRepository).save(any(Order.class));
        verifyNoInteractions(rabbitAmqpTemplate);
    }

    @Test
    void shouldPropagateExceptionWhenInventoryServiceFails() {
        // given
        OrderRequest request = new OrderRequest("CLAV-001", 1);
        when(inventoryClient.getInventoryBySku("CLAV-001")).thenThrow(new RuntimeException("Inventory unavailable"));

        // when / then
        assertThrows(RuntimeException.class, () -> orderService.placeOrder(request));
        verifyNoInteractions(orderRepository);
        verifyNoInteractions(rabbitAmqpTemplate);
    }
}
