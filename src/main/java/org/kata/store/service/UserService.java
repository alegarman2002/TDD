package org.kata.store.service;

import org.kata.store.domain.User;
import org.kata.store.exception.UserAlreadyExistsException;
import org.kata.store.repository.UserRepository;

public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public void register(long id, String name, String surname) {
        User user = new User(id, name, surname);
        ensureIdIsAvailable(id);
        userRepository.save(user);
    }

    private void ensureIdIsAvailable(long id) {
        if (userRepository.existsById(id)) {
            throw new UserAlreadyExistsException(id);
        }
    }
}
