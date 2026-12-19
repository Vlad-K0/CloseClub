package com.vladko.closeclub.repository;

import com.vladko.closeclub.entity.UserAccessKey;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface UserAccessKeyRepository extends JpaRepository<UserAccessKey, UUID> {

    @Query("SELECT k FROM UserAccessKey k WHERE k.isActive = true AND k.idUser.id = :userId ORDER BY k.createdAt DESC")
    List<UserAccessKey> getUserActiveKeys(@Param("userId") Integer idUser);

}
