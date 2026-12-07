package com.panchill.orders.repository;

import com.panchill.orders.model.Order;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class InMemoryOrderRepository implements OrderRepository{

    private final Map<UUID, Order> orders = new HashMap<>();

    @Override
    public Optional<Order> findById(UUID id) {
        return Optional.ofNullable(orders.get(id));
    }

    @Override
    public void save(Order order) {
        if (order == null){
            throw new IllegalArgumentException("Order не может быть null");
        }
        orders.put(order.getId(), order);
    }
}
