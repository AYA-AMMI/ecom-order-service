package com.ayaammi.ecomorderservice.services;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class OrderService {

    private final RestTemplate restTemplate;

    public OrderService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public String placeOrder(String productId){
        //appelé le service invetory pour verifier le stock
        String response = restTemplate.getForObject(
                "http://localhost:8081/inventory/"+productId,
                String.class
        );
        return "IN STOCK".equals(response)?
                "order placed" :
                "Product Out Of Stock";
    }
}
