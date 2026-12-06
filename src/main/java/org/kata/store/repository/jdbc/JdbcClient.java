package org.kata.store.repository.jdbc;

import org.kata.store.repository.RepositoryException;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Opens and closes connections and turns {@link SQLException} into {@link RepositoryException},
 * so the repositories only contain SQL and row mapping.
 */
final class JdbcClient {

    @FunctionalInterface
    interface ParameterBinder {
        void bind(PreparedStatement statement) throws SQLException;
    }

    @FunctionalInterface
    interface RowsReader<T> {
        T read(ResultSet rows) throws SQLException;
    }

    static final ParameterBinder NO_PARAMETERS = statement -> {
        // the statement has no placeholders
    };

    private final DataSource dataSource;

    JdbcClient(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    void update(String sql, ParameterBinder parameters, String errorMessage) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            parameters.bind(statement);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryException(errorMessage, e);
        }
    }

    <T> T query(String sql, ParameterBinder parameters, RowsReader<T> reader, String errorMessage) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            parameters.bind(statement);
            try (ResultSet rows = statement.executeQuery()) {
                return reader.read(rows);
            }
        } catch (SQLException e) {
            throw new RepositoryException(errorMessage, e);
        }
    }
}
