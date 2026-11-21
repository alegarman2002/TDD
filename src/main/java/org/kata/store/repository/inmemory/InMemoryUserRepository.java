package org.kata.store.repository.inmemory;

import org.kata.store.domain.User;
import org.kata.store.repository.UserRepository;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryUserRepository implements UserRepository {

    private final Map<Long, User> users = new ConcurrentHashMap<>();

    @Override
    public void save(User user) {
        users.put(user.id(), user);
    }

    @Override
    public boolean existsById(long id) {
        return users.containsKey(id);
    }
}
