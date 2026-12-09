package com.javatechsolutions.lms.dao;

import com.javatechsolutions.lms.model.User;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface UserDAO {
    void saveUser(User user) throws SQLException;
    void deleteUser(int id) throws SQLException;
    Optional<User> findUser(int id) throws SQLException;
    List<User> findAllUsers()throws SQLException;
    Optional<User> findByEmail(String email)throws  SQLException;
    void updateUser(User user) throws SQLException;
}
