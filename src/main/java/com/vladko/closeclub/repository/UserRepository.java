package com.vladko.closeclub.repository;


import com.vladko.closeclub.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Integer> {
}
