package org.kata.store.repository;

/**
 * Technical failure of a repository (database unreachable, broken SQL...). It is not a business rule violation.
 */
public class RepositoryException extends RuntimeException {

    public RepositoryException(String message, Throwable cause) {
        super(message, cause);
    }
}
