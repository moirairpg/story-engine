package me.moirai.storyengine.common.security.authentication;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;

import jakarta.servlet.http.HttpServletResponse;
import me.moirai.storyengine.common.exception.RestException;
import me.moirai.storyengine.core.port.outbound.discord.DiscordAuthenticationPort;

@Service
public class SessionTerminationService {

    private static final Logger LOG = LoggerFactory.getLogger(SessionTerminationService.class);

    private static final String TOKEN_TYPE_HINT = "access_token";
    private static final String REVOCATION_FAILED = "Token revocation failed; the session cookies were cleared anyway";

    private final String clientId;
    private final String clientSecret;
    private final DiscordAuthenticationPort discordAuthenticationPort;
    private final SessionCookieWriter sessionCookieWriter;

    public SessionTerminationService(
            @Value("${moirai.discord.oauth.client-id}") String clientId,
            @Value("${moirai.discord.oauth.client-secret}") String clientSecret,
            DiscordAuthenticationPort discordAuthenticationPort,
            SessionCookieWriter sessionCookieWriter) {

        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.discordAuthenticationPort = discordAuthenticationPort;
        this.sessionCookieWriter = sessionCookieWriter;
    }

    public void terminate(String accessToken, HttpServletResponse response) {

        sessionCookieWriter.expireSessionCookies(response);

        try {
            discordAuthenticationPort.logout(clientId, clientSecret, accessToken, TOKEN_TYPE_HINT);
        } catch (RestException | RestClientException e) {
            LOG.warn(REVOCATION_FAILED, e);
        }
    }
}
