package com.example.daetaserver.global.oauth;

import com.example.daetaserver.global.security.JWT.TokenManager;
import com.example.daetaserver.global.security.JWT.TokenProperty;
import com.example.daetaserver.global.security.JWT.refreshToken.RefreshTokenRepository;
import com.example.daetaserver.global.security.JwtAuthenticationFilter;
import com.example.daetaserver.user.entity.User;
import com.example.daetaserver.user.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.user.OAuth2User;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OAuth2LoginSuccessHandlerTests {
    private final UserRepository users = mock(UserRepository.class);
    private final Authentication authentication = mock(Authentication.class);

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void activeUserReceivesAnAccessTokenAcceptedByTheJwtFilter() throws Exception {
        loginAs(User.builder().id("member").build());
        TokenManager tokens = new TokenManager(new TokenProperty("test-key-".repeat(8)),
                mock(RefreshTokenRepository.class));
        MockHttpServletResponse loginResponse = new MockHttpServletResponse();
        new OAuth2LoginSuccessHandler(users, tokens)
                .onAuthenticationSuccess(new MockHttpServletRequest(), loginResponse, authentication);

        assertEquals(200, loginResponse.getStatus());
        String accessToken = JsonMapper.builder().build().readTree(loginResponse.getContentAsString())
                .path("data").path("accessToken").asString();
        MockHttpServletRequest apiRequest = new MockHttpServletRequest();
        apiRequest.addHeader("Authorization", "Bearer " + accessToken);
        new JwtAuthenticationFilter(tokens).doFilter(apiRequest, new MockHttpServletResponse(),
                (request, response) -> {
                    Authentication jwt = SecurityContextHolder.getContext().getAuthentication();
                    assertNotNull(jwt);
                    assertEquals("member", jwt.getName());
                    assertTrue(jwt.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_USER")));
                });
    }

    @Test
    void withdrawnUserReceivesDeleteUserWithoutTokensOrSession() throws Exception {
        loginAs(User.builder().deleteAt(LocalDateTime.of(2025, 1, 1, 0, 0)).build());
        TokenManager tokens = mock(TokenManager.class);
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.getSession();
        SecurityContextHolder.getContext().setAuthentication(authentication);
        MockHttpServletResponse response = new MockHttpServletResponse();

        new OAuth2LoginSuccessHandler(users, tokens).onAuthenticationSuccess(request, response, authentication);

        assertEquals(403, response.getStatus());
        assertEquals("DELETE_USER", JsonMapper.builder().build().readTree(response.getContentAsString())
                .path("code").asString());
        assertNull(request.getSession(false));
        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verifyNoInteractions(tokens);
    }

    private void loginAs(User user) {
        OAuth2User principal = mock(OAuth2User.class);
        when(principal.getAttributes()).thenReturn(Map.of("sub", "google-subject"));
        when(authentication.getPrincipal()).thenReturn(principal);
        when(users.findByProviderAndProviderId("google", "google-subject")).thenReturn(Optional.of(user));
    }
}
