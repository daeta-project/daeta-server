package com.example.daetaserver.chat.repository;

import com.example.daetaserver.chat.entity.Chatroom;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChatroomRepository extends JpaRepository<Chatroom, String> {
    boolean existsByUser_IdAndChatbot_Id(String userId, String chatbotId);

}