package com.example.daetaserver.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, String> {
    @Query("""
        SELECT u FROM User u
        WHERE u.provider = :provider
          AND u.providerId = :providerId
          AND u.deleteAt IS NOT NULL
    """)
    Optional<User> findByProviderAndProviderId(
            @Param("provider") String provider,
            @Param("providerId") String providerId
    );
}
