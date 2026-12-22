package com.ayaammi.ecomorderservice.controller;

import com.ayaammi.ecomorderservice.config.SecurityConfig;
import com.ayaammi.ecomorderservice.dto.OrderRequest;
import com.ayaammi.ecomorderservice.dto.OrderResponse;
import com.ayaammi.ecomorderservice.model.OrderStatus;
import com.ayaammi.ecomorderservice.services.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrderController.class)
@Import(SecurityConfig.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrderService orderService;

    @Test
    void shouldReturn401WhenNoTokenProvided() throws Exception {
        String payload = """
                {
                  "skuCode": "CLAV-001",
                  "quantity": 2
                }
                """;

        mockMvc.perform(post("/order")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturn403WhenAdminWithoutUserRolePlacesOrder() throws Exception {
        String payload = """
                {
                  "skuCode": "CLAV-001",
                  "quantity": 2
                }
                """;

        mockMvc.perform(post("/order")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_admin")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldReturn400WhenQuantityIsNotPositive() throws Exception {
        String invalidPayload = """
                {
                  "skuCode": "CLAV-001",
                  "quantity": 0
                }
                """;

        mockMvc.perform(post("/order")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_user")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidPayload))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn201WhenUserPlacesValidOrder() throws Exception {
        when(orderService.placeOrder(any(OrderRequest.class)))
                .thenReturn(new OrderResponse("ORD-12345678", "CLAV-001", 2, OrderStatus.PLACED, LocalDateTime.now(), "order placed Successfully"));

        String payload = """
                {
                  "skuCode": "CLAV-001",
                  "quantity": 2
                }
                """;

        mockMvc.perform(post("/order")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_user")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PLACED"));
    }
}
