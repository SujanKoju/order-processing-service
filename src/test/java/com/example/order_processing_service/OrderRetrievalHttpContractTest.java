package com.example.order_processing_service;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;

class OrderRetrievalHttpContractTest {

    private final OrderService orderService = mock(OrderService.class);
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new OrderController(orderService))
                .setControllerAdvice(new ApiExceptionHandler())
                .build();
    }

    @Test
    void shouldReturnExistingOrderWithOkStatus() throws Exception {
        when(orderService.getOrder("ORD-001"))
                .thenReturn(new Order("ORD-001", OrderStatus.PENDING));

        mockMvc.perform(get("/orders/ORD-001"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(jsonPath("$.id").value("ORD-001"))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void shouldReturnNotFoundForUnknownOrder() throws Exception {
        when(orderService.getOrder("ORD-999"))
                .thenThrow(new OrderNotFoundException("ORD-999"));

        mockMvc.perform(get("/orders/ORD-999"))
                .andExpect(status().isNotFound())
                .andExpect(content().string(""));
    }

    @Test
    void shouldReturnAllOrdersWithOkStatus() throws Exception {
        when(orderService.getAllOrders()).thenReturn(List.of(
                new Order("ORD-001", OrderStatus.PENDING),
                new Order("ORD-002", OrderStatus.PENDING)));

        mockMvc.perform(get("/orders"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].id", containsInAnyOrder("ORD-001", "ORD-002")))
                .andExpect(jsonPath("$[*].status", containsInAnyOrder("PENDING", "PENDING")));
    }

    @Test
    void shouldReturnEmptyJsonArrayWhenRepositoryIsEmpty() throws Exception {
        when(orderService.getAllOrders()).thenReturn(List.of());

        mockMvc.perform(get("/orders"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }
}
