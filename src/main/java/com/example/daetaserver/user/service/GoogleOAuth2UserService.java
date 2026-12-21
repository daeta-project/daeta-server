package com.example.daetaserver.user.service;

import com.example.daetaserver.global.error.CustomException;
import com.example.daetaserver.global.error.ErrorCode;
import com.example.daetaserver.user.entity.User;
import com.example.daetaserver.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;

import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.user.OAuth2User;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class GoogleOAuth2UserService
        extends DefaultOAuth2UserService {

    private final UserRepository userRepository;

    @Override
    @Transactional
    public OAuth2User loadUser(
            OAuth2UserRequest userRequest
    ) throws OAuth2AuthenticationException {

        // 1. 구글 사용자 정보 조회
        OAuth2User oAuth2User =
                super.loadUser(userRequest);

        // 2. 구글 사용자 정보 추출
        Map<String, Object> attributes =
                oAuth2User.getAttributes();

        String providerId =
                (String) attributes.get("sub");

        String email =
                (String) attributes.get("email");

        String name =
                (String) attributes.get("name");

        try{
            if (name.length() > 20) {
                throw new CustomException(ErrorCode.LONG_NAME);
            }
            // 3. 기존 회원 조회
            User user = userRepository
                    .findByProviderAndProviderId(
                            "google",
                            providerId
                    )
                    .orElseGet(() -> {

                        // 4. 신규 회원가입
                        User newUser = User.builder()
                                .email(email)
                                .name(name)
                                .provider("google")
                                .providerId(providerId)
                                .createdAt(LocalDateTime.now())
                                .build();

                        return userRepository.save(newUser);
                    });

            if (user.getDeleteAt()!=null){
                throw new CustomException(ErrorCode.DELETE_USER);
            }
            // 5. OAuth2 인증 객체 반환
            return oAuth2User;
        } catch (CustomException e) {

            ErrorCode errorCode = e.getErrorCode();

            OAuth2Error oauth2Error = new OAuth2Error(
                    errorCode.name(),
                    errorCode.getMessage(),
                    null
            );

            throw new OAuth2AuthenticationException(
                    oauth2Error,
                    errorCode.getMessage(),
                    e
            );
        }

    }
}