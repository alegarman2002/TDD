package org.kata.store.repository.jdbc;

import org.kata.store.domain.User;
import org.kata.store.repository.RepositoryException;
import org.kata.store.repository.UserRepository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class JdbcUserRepository implements UserRepository {

    private static final String UPSERT = """
            INSERT INTO users (id, name, surname) VALUES (?, ?, ?)
            ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, surname = EXCLUDED.surname""";
    private static final String EXISTS = "SELECT 1 FROM users WHERE id = ?";

    private final DataSource dataSource;

    public JdbcUserRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void save(User user) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(UPSERT)) {
            statement.setLong(1, user.id());
            statement.setString(2, user.name());
            statement.setString(3, user.surname());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryException("Could not save user " + user.id(), e);
        }
    }

    @Override
    public boolean existsById(long id) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(EXISTS)) {
            statement.setLong(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        } catch (SQLException e) {
            throw new RepositoryException("Could not check user " + id, e);
        }
    }
}
