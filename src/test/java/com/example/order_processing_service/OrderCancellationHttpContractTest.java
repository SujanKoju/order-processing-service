package com.example.order_processing_service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class OrderCancellationHttpContractTest {

    private final OrderService orderService = mock(OrderService.class);
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new OrderController(orderService))
                .setControllerAdvice(new ApiExceptionHandler())
                .build();
    }

    @Test
    void shouldReturnCancelledOrderWithOkStatus() throws Exception {
        when(orderService.cancelOrder("ORD-001"))
                .thenReturn(new Order("ORD-001", OrderStatus.CANCELLED));

        mockMvc.perform(post("/orders/ORD-001/cancel"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(jsonPath("$.id").value("ORD-001"))
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }

    @Test
    void shouldReturnNotFoundForUnknownOrder() throws Exception {
        when(orderService.cancelOrder("ORD-999"))
                .thenThrow(new OrderNotFoundException("ORD-999"));

        mockMvc.perform(post("/orders/ORD-999/cancel"))
                .andExpect(status().isNotFound())
                .andExpect(content().string(""));
    }

    @Test
    void shouldReturnConflictForOrderInInvalidState() throws Exception {
        when(orderService.cancelOrder("ORD-003"))
                .thenThrow(new InvalidOrderStateException("ORD-003", OrderStatus.PROCESSING));

        mockMvc.perform(post("/orders/ORD-003/cancel"))
                .andExpect(status().isConflict())
                .andExpect(content().string(""));
    }
}
