package com.ayaammi.ecomorderservice.client;

import com.ayaammi.ecomorderservice.dto.Inventory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class InventoryClient {

    private final RestClient restClient;

    public InventoryClient(RestClient restClient) {
        this.restClient = restClient;
    }

    public Inventory getInventoryBySku(String skuCode) {
        return restClient.get()
                .uri("/inventory/{skuCode}", skuCode)
                .retrieve()
                .body(Inventory.class);
    }
}
q