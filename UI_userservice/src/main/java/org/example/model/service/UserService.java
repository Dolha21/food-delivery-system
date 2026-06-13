package org.example.model.service;

import org.example.model.entity.User;
import org.example.model.repository.UserRepository;

import java.sql.SQLException;
import java.util.List;

public class UserService {
    private final UserRepository userRepo;

    public UserService(UserRepository userRepo) {
        this.userRepo = userRepo;
    }

    public User authenticate(String username, String password) throws SQLException {
        return userRepo.authenticate(username, password);
    }

    public List<User> getRestaurants() throws SQLException {
        return userRepo.findAllRestaurants();
    }

    public void removeUser(int id) throws SQLException {
        userRepo.deleteUser(id);
    }
}