package com.example.daetaserver.chat.presentation.dto;

import java.time.LocalDateTime;

public record DeleteChatDTO(
        LocalDateTime startAt,
        LocalDateTime endAt
) {
}
