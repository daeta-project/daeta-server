package com.example.daetaserver.global.oauth;

import com.example.daetaserver.global.error.ErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class OAuth2LoginFailureHandler
        implements AuthenticationFailureHandler {

    private final ObjectMapper objectMapper;

    @Override
    public void onAuthenticationFailure(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException exception
    ) throws IOException {

        // 기본 응답 설정
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        // 기본값 설정
        int status = HttpServletResponse.SC_UNAUTHORIZED;
        String message = "OAuth2 로그인에 실패했습니다.";

        // OAuth2 인증 예외 확인
        if (exception instanceof OAuth2AuthenticationException oauthException) {

            String errorCode = oauthException
                    .getError()
                    .getErrorCode();

            try {
                // 전달받은 에러 코드에 해당하는 ErrorCode 조회
                ErrorCode error = ErrorCode.valueOf(errorCode);

                status = error.getStatus().value();
                message = error.getMessage();

            } catch (IllegalArgumentException ignored) {
                // 등록되지 않은 에러 코드는 기본 응답 사용
            }
        }

        response.setStatus(status);

        Map<String, Object> result = Map.of(
                "success", false,
                "message", message
        );

        objectMapper.writeValue(
                response.getWriter(),
                result
        );
    }
}