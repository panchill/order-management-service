package com.panchill.orders.service;

import com.panchill.orders.exception.OrderNotFoundException;
import com.panchill.orders.model.Order;
import com.panchill.orders.model.OrderStatus;
import com.panchill.orders.repository.OrderRepository;

import java.util.UUID;

public class OrderService {

    private final OrderRepository repository;

    public OrderService(OrderRepository repository)
    {
        this.repository = repository;
    }

    public Order getById(UUID id) {
        return repository.findById(id).orElseThrow(() -> new OrderNotFoundException(id));
    }

    public void addOrder(Order order) {
        if (order == null){
            throw new IllegalArgumentException("Order не может быть null");
        }
        repository.save(order);
    }

    public void cancelOrder(UUID id)
    {
        Order order = getById(id);
        order.cancel();
        repository.save(order);
    }
}
