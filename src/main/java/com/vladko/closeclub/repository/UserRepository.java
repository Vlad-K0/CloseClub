package com.vladko.closeclub.repository;

import com.vladko.closeclub.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface UserRepository extends JpaRepository<User, Integer> {

    @Query(
            "SELECT DISTINCT u FROM User u LEFT JOIN FETCH u.keys ")
    List<User> getAllUsers();
}
