package org.kata.store.cucumber;

import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.kata.store.domain.Order;
import org.kata.store.domain.OrderStatus;
import org.kata.store.exception.StoreException;
import org.kata.store.repository.OrderRepository;
import org.kata.store.repository.UserRepository;
import org.kata.store.repository.inmemory.InMemoryOrderRepository;
import org.kata.store.repository.inmemory.InMemoryUserRepository;
import org.kata.store.service.OrderService;
import org.kata.store.service.UserService;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Steps only translate Gherkin into calls to the real application: services + in-memory repositories.
 * Cucumber creates a new instance per scenario, so scenarios do not share state.
 */
public class OrderSteps {

    private static final BigDecimal DEFAULT_PRICE = new BigDecimal("50.0");

    private OrderRepository orderRepository;
    private UserService userService;
    private OrderService orderService;

    private long currentUserId;
    private long currentOrderId;
    private StoreException rejection;

    @Before
    public void wireTheStore() {
        UserRepository userRepository = new InMemoryUserRepository();
        orderRepository = new InMemoryOrderRepository();
        userService = new UserService(userRepository);
        orderService = new OrderService(userRepository, orderRepository);
    }

    @Given("un usuario con id {long} llamado {string} {string}")
    public void unUsuarioLlamado(long userId, String name, String surname) {
        userService.register(userId, name, surname);
        currentUserId = userId;
    }

    @Given("un pedido en estado {string}")
    public void unPedidoEnEstado(String status) {
        Order order = new Order(orderRepository.nextId(), currentUserId, OrderStatus.valueOf(status), DEFAULT_PRICE);
        orderRepository.save(order);
        currentOrderId = order.id();
    }

    @When("el usuario {long} crea un pedido de {bigdecimal} euros")
    public void elUsuarioCreaUnPedido(long userId, BigDecimal price) {
        attempt(() -> {
            Order created = orderService.createOrder(userId, price);
            currentOrderId = created.id();
        });
    }

    @When("avanzo el pedido")
    public void avanzoElPedido() {
        attempt(() -> orderService.advanceOrder(currentOrderId));
    }

    @When("cambio el pedido al estado {string}")
    public void cambioElPedidoAlEstado(String target) {
        attempt(() -> orderService.changeStatus(currentOrderId, OrderStatus.valueOf(target)));
    }

    @Then("el pedido está en estado {string}")
    public void elPedidoEstaEnEstado(String expectedStatus) {
        Order order = orderRepository.findById(currentOrderId).orElseThrow();
        assertEquals(OrderStatus.valueOf(expectedStatus), order.status());
    }

    @Then("se rechaza con el mensaje {string}")
    public void seRechazaConElMensaje(String expectedMessage) {
        assertNotNull(rejection, "Expected the operation to be rejected, but it succeeded");
        assertEquals(expectedMessage, rejection.getMessage());
    }

    private void attempt(Runnable action) {
        try {
            action.run();
        } catch (StoreException e) {
            rejection = e;
        }
    }
}
