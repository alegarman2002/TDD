package org.kata.store.repository.jdbc;

import org.kata.store.domain.User;
import org.kata.store.repository.UserRepository;

import javax.sql.DataSource;
import java.sql.ResultSet;

public class JdbcUserRepository implements UserRepository {

    private static final String UPSERT = """
            INSERT INTO users (id, name, surname) VALUES (?, ?, ?)
            ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, surname = EXCLUDED.surname""";
    private static final String EXISTS = "SELECT 1 FROM users WHERE id = ?";

    private final JdbcClient jdbc;

    public JdbcUserRepository(DataSource dataSource) {
        this.jdbc = new JdbcClient(dataSource);
    }

    @Override
    public void save(User user) {
        jdbc.update(UPSERT, statement -> {
            statement.setLong(1, user.id());
            statement.setString(2, user.name());
            statement.setString(3, user.surname());
        }, "Could not save user " + user.id());
    }

    @Override
    public boolean existsById(long id) {
        return jdbc.query(EXISTS, statement -> statement.setLong(1, id), ResultSet::next,
                "Could not check user " + id);
    }
}
