package org.kata.store.service;

import org.kata.store.domain.User;
import org.kata.store.repository.UserRepository;

public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public void register(long id, String name, String surname) {
        userRepository.save(new User(id, name, surname));
    }
}
