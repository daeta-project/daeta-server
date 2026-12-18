package com.example.daetaserver.global.error;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {
    ERROR_AI_API(HttpStatus.BAD_GATEWAY, "ai와의 통신 중 오류 발생"),

    DELETE_USER(HttpStatus.UNAUTHORIZED, "삭제된 유저 정보입니다"),

    NOT_FOUND_USER(HttpStatus.NOT_FOUND, "해당하는 유저를 찾을 수 없습니다"),
    LONG_NAME(HttpStatus.CONFLICT, "이름이 너무 깁니다"),

    EXIST_CHATROOM(HttpStatus.CONFLICT, "이미 존재하는 채팅방이 있습니다"),
    NOT_FOUND_CHATROOM(HttpStatus.NOT_FOUND, "해당하는 채팅방을 찾을 수 없습니다"),
    IS_NOT_YOUR_CHATROOM(HttpStatus.FORBIDDEN, "본인의 채팅방이 아닙니다"),

    NOT_FOUND_CHATBOT(HttpStatus.NOT_FOUND, "해당하는 챗봇을 찾을 수 없습니다"),

    NOT_FOUND_WAY(HttpStatus.INTERNAL_SERVER_ERROR, "해당 방법을 찾을 수 없음"),

    LOGIN_FALSE(HttpStatus.UNAUTHORIZED, "아이디 또는 비밀번호가 틀렸습니다");

    private final HttpStatus status;
    private final String message;
}
