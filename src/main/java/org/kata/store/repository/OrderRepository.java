package org.kata.store.repository;

import org.kata.store.domain.Order;

public interface OrderRepository {

    long nextId();

    void save(Order order);
}
