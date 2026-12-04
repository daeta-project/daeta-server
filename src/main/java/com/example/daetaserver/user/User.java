package com.example.daetaserver.user;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@NoArgsConstructor
@Builder
@Getter
@AllArgsConstructor
@Table(name = "users")
public class User {
    
    //기본키
    @Id
    @Builder.Default
    private String id = UUID.randomUUID().toString();
    
    //사용자 이름
    @Column(nullable = false, length = 20)
    private String name;

    @Column(nullable = false, unique = true)
    private String email; // 구글 계정 식별용 이메일

    private String profileUrl;

    @Column(nullable = false)
    private String provider;

    @Column(nullable = false, unique = true)
    private String providerId;

    @CreatedDate
    @Column(name = "createdAt", nullable = false, updatable = false)
    private LocalDateTime createdAt; // 생성 날짜

    @Column(name = "delete_at")
    @Builder.Default
    private LocalDateTime deleteAt = null;
    public void withdraw() {
        if (deleteAt == null) {
            deleteAt = LocalDateTime.now();
        }
    }
}
