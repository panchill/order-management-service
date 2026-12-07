package com.panchill.orders.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

public class OrderTest {

    @Test
    void shouldCreateOrderWithNewStatus() {
        Order order = new Order(UUID.randomUUID());

        assertEquals(OrderStatus.NEW, order.getStatus());
    }

    @Test
    void shouldCancelNewOrder()
    {
        Order order = new Order(UUID.randomUUID());

        order.cancel();

        assertEquals(OrderStatus.CANCELLED, order.getStatus());
    }

    @Test
    void shouldThrowExceptionWhenCancellingConfirmedOrder()
    {
        Order order = new Order(UUID.randomUUID());
        order.addItem(new OrderItem(new Product("Cheeps", new BigDecimal("124.12")), 2));
        order.confirm();

        assertThrows(IllegalStateException.class, order::cancel);
        assertEquals(OrderStatus.CONFIRMED, order.getStatus());
    }

    @Test
    void shouldThrowExceptionWhenCancellingCancelledOrder()
    {
        Order order = new Order(UUID.randomUUID());
        order.cancel();

        assertThrows(IllegalStateException.class, order::cancel);
        assertEquals(OrderStatus.CANCELLED, order.getStatus());
    }

    @Test
    void shouldThrowExceptionWhenConfirmingCancelledOrder()
    {
        Order order = new Order(UUID.randomUUID());
        order.addItem(new OrderItem(new Product("Cheeps", new BigDecimal("124.12")), 2));
        order.cancel();

        assertThrows(IllegalStateException.class, order::confirm);
        assertEquals(OrderStatus.CANCELLED, order.getStatus());
    }

    @Test
    void shouldThrowExceptionWhenAddingItemToCancelledOrder()
    {
        Order order = new Order(UUID.randomUUID());
        OrderItem item1 = new OrderItem(new Product("Cheeps", new BigDecimal("124.12")), 2);
        OrderItem item2 = new OrderItem(new Product("Snacks", new BigDecimal("14.12")), 2);
        order.addItem(item1);
        order.cancel();

        assertThrows(IllegalStateException.class, () -> order.addItem(item2));
        assertEquals(OrderStatus.CANCELLED, order.getStatus());
        assertEquals(List.of(item1), order.getItems());
        assertEquals(new BigDecimal("248.24"), order.getTotalPrice());
    }

    @Test
    void shouldPreserveItemsAndTotalPriceWhenCancellingOrder()
    {
        Order order = new Order(UUID.randomUUID());
        OrderItem item1 = new OrderItem(new Product("Cheeps", new BigDecimal("124.12")), 2);
        order.addItem(item1);

        order.cancel();

        assertEquals(OrderStatus.CANCELLED, order.getStatus());
        assertEquals(List.of(item1), order.getItems());
        assertEquals(new BigDecimal("248.24"), order.getTotalPrice());
    }

    static Stream<Arguments> totalPriceCases() {
        return Stream.of(
                Arguments.of(
                        "Empty order",
                        new BigDecimal("0"),
                        List.of()
                ),
                Arguments.of(
                        "Single item with one unit",
                        new BigDecimal("21"),
                        List.of(new OrderItem(new Product("Cheeps", new BigDecimal("21")), 1))
                ),
                Arguments.of(
                        "Single item with multiple units",
                        new BigDecimal("22"),
                        List.of(new OrderItem(new Product("Soap", new BigDecimal("11")), 2))
                ),
                Arguments.of(
                        "Multiple different items",
                        new BigDecimal("259"),
                        List.of(new OrderItem(new Product("Chocolate", new BigDecimal("111")), 2),
                                new OrderItem(new Product("Marmelade", new BigDecimal("11")), 3),
                                new OrderItem(new Product("Candy", new BigDecimal("1")), 4))
                ),
                Arguments.of(
                        "Fractional price",
                        new BigDecimal("222.222"),
                        List.of(new OrderItem(new Product("Chocolate", new BigDecimal("111.111")), 2))
                ),
                Arguments.of(
                        "Large quantity",
                        new BigDecimal("2000000"),
                        List.of(new OrderItem(new Product("Chocolate", new BigDecimal("1")), 2000000))
                )
        );
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("totalPriceCases")
    void shouldCorrectlyCalculateTotalPrice(String caseName, BigDecimal expected, List<OrderItem> items){
        Order order = new Order(UUID.randomUUID());
        for (OrderItem item : items) {
            order.addItem(item);
        }
        assertEquals(expected, order.getTotalPrice());
    }

    @Test
    void shouldThrowExceptionWhenIdIsNull(){
        assertThrows(IllegalArgumentException.class, () -> new Order(null));
    }

    @Test
    void shouldThrowExceptionWhenConfirmingEmptyOrder(){
        Order order = new Order(UUID.randomUUID());
        assertThrows(IllegalStateException.class, order::confirm);
    }

    @Test
    void shouldConfirmNonEmptyOrder(){
        Order order = new Order(UUID.randomUUID());
        OrderItem item1 = new OrderItem(new Product("Cheeps", new BigDecimal("124.12")), 2);
        order.addItem(item1);
        order.confirm();
        assertEquals(OrderStatus.CONFIRMED, order.getStatus());
    }

    @Test
    void shouldThrowExceptionWhenConfirmingAlreadyConfirmedOrder(){
        Order order = new Order(UUID.randomUUID());
        OrderItem item1 = new OrderItem(new Product("Cheeps", new BigDecimal("124.12")), 2);
        order.addItem(item1);
        order.confirm();
        assertThrows(IllegalStateException.class, order::confirm);
    }

    @Test
    void shouldThrowExceptionWhenAddingItemToConfirmedOrder(){
        Order order = new Order(UUID.randomUUID());
        OrderItem item1 = new OrderItem(new Product("Cheeps", new BigDecimal("124.12")), 2);
        order.addItem(item1);
        order.confirm();
        assertThrows(IllegalStateException.class, () -> order.addItem(item1));
    }

    @Test
    void shouldProtectInternalItemsList(){
        Order order = new Order(UUID.randomUUID());
        OrderItem item1 = new OrderItem(new Product("Cheeps", new BigDecimal("124.12")), 2);
        order.addItem(item1);
        List<OrderItem> items = order.getItems();
        items.clear();
        assertEquals(1, order.getItems().size());
    }

    @Test
    void shouldThrowExceptionWhenAddingNullItem(){
        Order order = new Order(UUID.randomUUID());
        assertThrows(IllegalArgumentException.class, () -> order.addItem(null));
    }

    @Test
    void shouldReturnCorrectOrderId(){
        UUID uuid = UUID.randomUUID();
        Order order = new Order(uuid);
        assertEquals(uuid, order.getId());
    }
}
