package org.kata.store.repository.jdbc;

import org.kata.store.domain.Order;
import org.kata.store.domain.OrderStatus;
import org.kata.store.repository.OrderRepository;
import org.kata.store.repository.RepositoryException;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class JdbcOrderRepository implements OrderRepository {

    private static final String NEXT_ID = "SELECT nextval('order_id_seq')";
    private static final String UPSERT = """
            INSERT INTO orders (id, user_id, status, price) VALUES (?, ?, ?, ?)
            ON CONFLICT (id) DO UPDATE SET status = EXCLUDED.status, price = EXCLUDED.price""";
    private static final String FIND_BY_ID = "SELECT id, user_id, status, price FROM orders WHERE id = ?";

    private final DataSource dataSource;

    public JdbcOrderRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public long nextId() {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(NEXT_ID);
             ResultSet result = statement.executeQuery()) {
            result.next();
            return result.getLong(1);
        } catch (SQLException e) {
            throw new RepositoryException("Could not generate an order id", e);
        }
    }

    @Override
    public void save(Order order) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(UPSERT)) {
            statement.setLong(1, order.id());
            statement.setLong(2, order.userId());
            statement.setString(3, order.status().name());
            statement.setBigDecimal(4, order.price());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryException("Could not save order " + order.id(), e);
        }
    }

    @Override
    public Optional<Order> findById(long id) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(FIND_BY_ID)) {
            statement.setLong(1, id);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return Optional.empty();
                }
                return Optional.of(new Order(
                        result.getLong("id"),
                        result.getLong("user_id"),
                        OrderStatus.valueOf(result.getString("status")),
                        result.getBigDecimal("price")));
            }
        } catch (SQLException e) {
            throw new RepositoryException("Could not find order " + id, e);
        }
    }
}
