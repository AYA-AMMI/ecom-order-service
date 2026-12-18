package com.ayaammi.ecomorderservice.services;

import com.ayaammi.ecomorderservice.dto.Inventory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;


@Service
public class OrderService {


    private final RestClient restClient;

    public OrderService(RestClient restClient) {

        this.restClient = restClient;
    }

    public String placeOrder(String productId){
        //appelé le service invetory pour verifier le stock

        ResponseEntity<Inventory> entity = restClient.get().
                uri("http://localhost:8081/inventory/{productId}",productId)
                .retrieve()
                .toEntity(Inventory.class);

        if(entity.getBody() != null && entity.getBody().getQuantity()>0){
            updateInventory(entity.getBody());
            return "order placed Successfully";
        }else{
            return "Product Out Of Stock";
        }

    }

    private void updateInventory(Inventory inventory) {
        inventory.setQuantity(inventory.getQuantity()-1);
        restClient.post()
                .uri("http://localhost:8081/inventory")
                .body(inventory)
                .retrieve()
                .toBodilessEntity();
    }
}
