package com.panchill.orders.service;

import com.panchill.orders.exception.OrderNotFoundException;
import com.panchill.orders.model.Order;
import com.panchill.orders.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OrderServiceUnitTest {

    @Mock
    private OrderRepository repository;

    @InjectMocks
    private OrderService service;

    @Test
    void shouldReturnOrderWhenFound()
    {
        UUID uuid = UUID.randomUUID();
        Order order = new Order(uuid);
        when(repository.findById(uuid)
                ).thenReturn(Optional.of(order));

        Order getOrder = service.getById(uuid);

        verify(repository).findById(uuid);
        assertEquals(order, getOrder);
    }

    @Test
    void shouldThrowExceptionWhenOrderNotFound()
    {
        UUID uuid = UUID.randomUUID();
        when(repository.findById(uuid)
        ).thenReturn(Optional.empty());

        assertThrows(OrderNotFoundException.class, () -> service.getById(uuid));
        verify(repository).findById(uuid);
    }

    @Test
    void shouldSaveOrder()
    {
        UUID uuid = UUID.randomUUID();
        Order order = new Order(uuid);

        service.addOrder(order);

        verify(repository).save(order);
    }

    @Test
    void shouldThrowExceptionWhenOrderIsNull()
    {
        assertThrows(IllegalArgumentException.class, () -> service.addOrder(null));
        verifyNoInteractions(repository);
    }
}
