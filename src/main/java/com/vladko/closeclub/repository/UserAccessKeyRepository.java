package com.vladko.closeclub.repository;

import com.vladko.closeclub.entity.UserAccessKey;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface UserAccessKeyRepository extends JpaRepository<UserAccessKey, UUID> {
}
