package com.example.daetaserver.chat.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;

import java.time.LocalDateTime;

@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
public class Chat {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Size(max = 400)
    @Column(nullable = false)
    String content;

    @ManyToOne
    Chatroom chatroom;

    @CreatedDate
    LocalDateTime creatAt;

    @Enumerated(value = EnumType.STRING)
    Sender sender;
}
