package com.example.daetaserver.global.oauth;

import com.example.daetaserver.global.common.TokensDTO;
import com.example.daetaserver.global.security.JWT.TokenManager;
import com.example.daetaserver.user.User;
import com.example.daetaserver.user.UserRepository;
import lombok.RequiredArgsConstructor;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class OAuth2LoginSuccessHandler
        implements AuthenticationSuccessHandler {

    private final UserRepository userRepository;
    private final TokenManager tokenManager;

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) throws IOException {

        // 1. OAuth2 사용자 정보 획득
        OAuth2User oAuth2User =
                (OAuth2User) authentication.getPrincipal();

        Map<String, Object> attributes =
                oAuth2User.getAttributes();

        String providerId =
                (String) attributes.get("sub");

        // 2. 회원 조회
        User user = userRepository
                .findByProviderAndProviderId(
                        "google",
                        providerId
                )
                .orElseThrow(
                        () -> new IllegalStateException(
                                "회원 정보를 찾을 수 없습니다."
                        )
                );

        // 3. JWT 발급
        TokensDTO tokensDTO =
                tokenManager.createToken(
                        user.getId()
                );

        // 4. 응답 반환
        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(HttpServletResponse.SC_OK);

        response.getWriter().write(
                """
                {
                    "success": true,
                    "data":{
                        "accessToken": "%s",
                        "refreshToken": "%s",
                        "memberId": "%s"
                    }
                }
                """.formatted(
                        tokensDTO.accessToken(),
                        tokensDTO.refreshToken(),
                        user.getId()
                )
        );
    }
}
