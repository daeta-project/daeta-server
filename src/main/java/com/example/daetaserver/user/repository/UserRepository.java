package com.example.daetaserver.user.repository;

import com.example.daetaserver.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, String> {
    Optional<User> findByProviderAndProviderId(String provider, String providerId);
}
