package com.example.simpletodo.model;

public interface IUserDAO {
    void createUser(User user);
    User findUserByEmail (String email);
    User validateLogin (String email, String password);
}