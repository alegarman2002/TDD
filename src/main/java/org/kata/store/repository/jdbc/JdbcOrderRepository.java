package org.kata.store.repository.jdbc;

import org.kata.store.domain.Order;
import org.kata.store.domain.OrderStatus;
import org.kata.store.repository.OrderRepository;

import javax.sql.DataSource;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class JdbcOrderRepository implements OrderRepository {

    private static final String NEXT_ID = "SELECT nextval('order_id_seq')";
    private static final String UPSERT = """
            INSERT INTO orders (id, user_id, status, price) VALUES (?, ?, ?, ?)
            ON CONFLICT (id) DO UPDATE SET status = EXCLUDED.status, price = EXCLUDED.price""";
    private static final String FIND_BY_ID = "SELECT id, user_id, status, price FROM orders WHERE id = ?";

    private final JdbcClient jdbc;

    public JdbcOrderRepository(DataSource dataSource) {
        this.jdbc = new JdbcClient(dataSource);
    }

    @Override
    public long nextId() {
        return jdbc.query(NEXT_ID, JdbcClient.NO_PARAMETERS, rows -> {
            rows.next();
            return rows.getLong(1);
        }, "Could not generate an order id");
    }

    @Override
    public void save(Order order) {
        jdbc.update(UPSERT, statement -> {
            statement.setLong(1, order.id());
            statement.setLong(2, order.userId());
            statement.setString(3, order.status().name());
            statement.setBigDecimal(4, order.price());
        }, "Could not save order " + order.id());
    }

    @Override
    public Optional<Order> findById(long id) {
        return jdbc.query(FIND_BY_ID, statement -> statement.setLong(1, id),
                rows -> rows.next() ? Optional.of(toOrder(rows)) : Optional.empty(),
                "Could not find order " + id);
    }

    private static Order toOrder(ResultSet row) throws SQLException {
        return new Order(
                row.getLong("id"),
                row.getLong("user_id"),
                OrderStatus.valueOf(row.getString("status")),
                row.getBigDecimal("price"));
    }
}
