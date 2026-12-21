package com.example.daetaserver.chat.presentation.dto;

import com.example.daetaserver.chat.entity.Chat;
import com.example.daetaserver.chat.entity.Sender;

import java.time.LocalDateTime;

public record ReadChatDTO(
        String content,
        Sender sender,
        LocalDateTime createAt
) {
    public ReadChatDTO EntityToDTO(Chat chat){
        return new ReadChatDTO(
                chat.getContent(),
                chat.getSender(),
                chat.getCreatAt()
        );
    }
}
