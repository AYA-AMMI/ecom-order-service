package com.ayaammi.ecomorderservice.controller;


import com.ayaammi.ecomorderservice.dto.OrderRequest;
import com.ayaammi.ecomorderservice.dto.OrderResponse;
import com.ayaammi.ecomorderservice.model.OrderStatus;
import com.ayaammi.ecomorderservice.services.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/order")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService){
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> placeOrder(@Valid @RequestBody OrderRequest orderRequest) {
        OrderResponse orderResponse = orderService.placeOrder(orderRequest);
        HttpStatus httpStatus = (orderResponse.status() == OrderStatus.PLACED)
                ? HttpStatus.CREATED
                : HttpStatus.BAD_REQUEST;
        return ResponseEntity.status(httpStatus).body(orderResponse);
    }
}
