package com.example.daetaserver.chat.service;

import com.example.daetaserver.chat.repository.ChatRepository;
import com.example.daetaserver.chat.entity.Chatroom;
import com.example.daetaserver.chat.presentation.dto.ReadChatDTO;
import com.example.daetaserver.chat.repository.ChatroomRepository;
import com.example.daetaserver.chatbot.repository.ChatbotRepository;
import com.example.daetaserver.chat.presentation.dto.DeleteChatDTO;
import com.example.daetaserver.chat.presentation.dto.SendMessageDTO;
import com.example.daetaserver.global.error.CustomException;
import com.example.daetaserver.global.error.ErrorCode;
import com.example.daetaserver.global.security.JWT.TokenManager;
import com.example.daetaserver.sse.SseClientService;
import com.example.daetaserver.user.entity.User;
import com.example.daetaserver.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ChatroomService {
    private final ChatroomRepository chatroomRepository;
    private final UserRepository userRepository;
    private final ChatbotRepository chatbotRepository;
    private final ChatRepository chatRepository;
    private final TokenManager tokenManager;
    private final SseClientService sseClientService;

    private void isYourChatroom(String chatroomId, String userId){
        Chatroom chatroom = chatroomRepository.findById(chatroomId)
                .orElseThrow(()-> new CustomException(ErrorCode.NOT_FOUND_CHATROOM));
        User user = userRepository.findById(userId)
                .orElseThrow(()->new CustomException(ErrorCode.NOT_FOUND_USER));
        if(!chatroom.getUser().equals(user)){
            throw new CustomException(ErrorCode.IS_NOT_YOUR_CHATROOM);
        }
    }

    public void createNewChatroom(String token, String chatbotId){
        final String userId = tokenManager.getSubject(token);

        if (chatroomRepository.existsByUser_IdAndChatbot_Id(userId,chatbotId)){
            throw new CustomException(ErrorCode.EXIST_CHATROOM);
        }

        Chatroom chatroom = Chatroom.builder()
                .user(userRepository.findById(userId).orElseThrow())
                .chatbot(chatbotRepository.findById(chatbotId).orElseThrow())
                .build();
        chatroomRepository.save(chatroom);
    }


    public List<ReadChatDTO> getChat(String token, LocalDateTime time, String id){
        isYourChatroom(id, tokenManager.getSubject(token));

        if (time==null){
            return chatRepository.findAllByChatroom_IdAndCreatAtAfter(id, time);
        }
        return chatRepository.findAllByChatroom_Id(id);
    }

    public void deleteChats(DeleteChatDTO dto, String token, String id){
        isYourChatroom(id, tokenManager.getSubject(token));

        chatRepository.deleteAllByChatroom_IdAndCreatAtBetween(id, dto.startAt(), dto.endAt());
    }

    public void sendChat(String token, String id, SendMessageDTO sendMessageDTO){
        Chatroom chatroom = chatroomRepository.findById(id)
                .orElseThrow(()->new CustomException(ErrorCode.NOT_FOUND_CHATROOM));
        String userId = tokenManager.getSubject(token);
        if (chatroom.getUser().getId().equals(userId)){
            throw new CustomException(ErrorCode.IS_NOT_YOUR_CHATROOM);
        }
        sseClientService.requestSse(userId, chatroom.getId(), sendMessageDTO.message());
    }

}
