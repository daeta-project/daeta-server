package com.example.daetaserver.global.oauth;

import com.example.daetaserver.user.entity.User;
import com.example.daetaserver.user.repository.UserRepository;
import com.example.daetaserver.user.service.GoogleOAuth2UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.RequestEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.web.client.RestOperations;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@DataJpaTest(properties = "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect")
class GoogleOAuth2UserServiceTests {
    @Autowired UserRepository users;

    @Test
    void googleSignupPersistsCreationTimeAndCannotRecreateAWithdrawnAccount() {
        RestOperations google = mock(RestOperations.class);
        when(google.exchange(any(RequestEntity.class),
                org.mockito.ArgumentMatchers.<ParameterizedTypeReference<Map<String, Object>>>any()))
                .thenReturn(ResponseEntity.ok(Map.of("sub", "subject", "name", "Member", "email", "member@example.test")));
        GoogleOAuth2UserService service = new GoogleOAuth2UserService(users);
        service.setRestOperations(google);
        ClientRegistration registration = ClientRegistration.withRegistrationId("google")
                .clientId("test-client")
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .redirectUri("https://app.example.test/callback")
                .authorizationUri("https://google.example.test/auth")
                .tokenUri("https://google.example.test/token")
                .userInfoUri("https://google.example.test/userinfo")
                .userNameAttributeName("sub")
                .build();
        OAuth2UserRequest request = new OAuth2UserRequest(registration,
                new OAuth2AccessToken(OAuth2AccessToken.TokenType.BEARER, "test-token", null, null));

        service.loadUser(request);
        users.flush();
        User user = users.findByProviderAndProviderId("google", "subject").orElseThrow();
        assertNotNull(user.getCreatedAt());
        service.loadUser(request);
        assertEquals(1, users.count());

        user.withdraw();
        users.flush();
        OAuth2AuthenticationException error = assertThrows(OAuth2AuthenticationException.class,
                () -> service.loadUser(request));
        assertEquals("DELETE_USER", error.getError().getErrorCode());
        assertEquals(1, users.count());
    }
}
