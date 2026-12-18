
package com.example.order_processing_service;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class OrderCalculatorTest {

    @Test
    void shouldCalculateOrderTotal() {

        // Arrange
        OrderCalculator calculator = new OrderCalculator();

        // Act
        int total = calculator.calculateTotal(100, 3);

        // Assert
        assertEquals(300, total);
    }


@Test
void shouldReturnZeroWhenQuantityIsZero() {
    OrderCalculator calculator = new OrderCalculator();

    int total = calculator.calculateTotal(100, 0);

    assertEquals(0, total);
}

@Test
void shouldReturnZeroWhenPriceIsZero() {
    OrderCalculator calculator = new OrderCalculator();

    int total = calculator.calculateTotal(0, 3);

    assertEquals(0, total);
}

}
