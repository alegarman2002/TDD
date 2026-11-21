package org.kata.store.service;

import org.kata.store.domain.Order;
import org.kata.store.domain.OrderStatus;
import org.kata.store.exception.OrderNotFoundException;
import org.kata.store.exception.UserNotFoundException;
import org.kata.store.repository.OrderRepository;
import org.kata.store.repository.UserRepository;

import java.math.BigDecimal;

public class OrderService {

    private final UserRepository userRepository;
    private final OrderRepository orderRepository;

    public OrderService(UserRepository userRepository, OrderRepository orderRepository) {
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
    }

    public Order createOrder(long userId, BigDecimal price) {
        ensureUserExists(userId);
        Order order = Order.create(orderRepository.nextId(), userId, price);
        orderRepository.save(order);
        return order;
    }

    public void advanceOrder(long orderId) {
        orderRepository.save(findOrderOrThrow(orderId).advance());
    }

    public void changeStatus(long orderId, OrderStatus target) {
        orderRepository.save(findOrderOrThrow(orderId).moveTo(target));
    }

    private void ensureUserExists(long userId) {
        if (!userRepository.existsById(userId)) {
            throw new UserNotFoundException(userId);
        }
    }

    private Order findOrderOrThrow(long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));
    }
}
