package org.kata.store.repository;

import org.kata.store.domain.Order;

import java.util.Optional;

public interface OrderRepository {

    long nextId();

    void save(Order order);

    Optional<Order> findById(long id);
}
