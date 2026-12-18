package me.moirai.storyengine.common.security.authentication;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletResponse;

import me.moirai.storyengine.common.exception.RestException;
import me.moirai.storyengine.core.port.outbound.discord.DiscordAuthenticationPort;

@ExtendWith(MockitoExtension.class)
public class SessionTerminationServiceTest {

    private static final String CLIENT_ID = "client-id";
    private static final String CLIENT_SECRET = "client-secret";
    private static final String ACCESS_TOKEN = "token";
    private static final String TOKEN_TYPE_HINT = "access_token";

    @Mock
    private DiscordAuthenticationPort discordAuthenticationPort;

    @Mock
    private SessionCookieWriter sessionCookieWriter;

    private SessionTerminationService service;
    private MockHttpServletResponse response;

    @BeforeEach
    public void setUp() {

        service = new SessionTerminationService(CLIENT_ID, CLIENT_SECRET, discordAuthenticationPort, sessionCookieWriter);
        response = new MockHttpServletResponse();
    }

    @Test
    public void shouldExpireTheCookiesAndRevokeTheToken() {

        // when
        service.terminate(ACCESS_TOKEN, response);

        // then
        verify(sessionCookieWriter).expireSessionCookies(response);
        verify(discordAuthenticationPort).logout(CLIENT_ID, CLIENT_SECRET, ACCESS_TOKEN, TOKEN_TYPE_HINT);
    }

    @Test
    public void shouldExpireTheCookiesWhenRevokingTheTokenFails() {

        // given
        doThrow(new RestException(HttpStatus.BAD_GATEWAY, "Discord is unavailable"))
                .when(discordAuthenticationPort).logout(CLIENT_ID, CLIENT_SECRET, ACCESS_TOKEN, TOKEN_TYPE_HINT);

        // when / then
        assertThatCode(() -> service.terminate(ACCESS_TOKEN, response)).doesNotThrowAnyException();
        verify(sessionCookieWriter).expireSessionCookies(response);
    }
}
