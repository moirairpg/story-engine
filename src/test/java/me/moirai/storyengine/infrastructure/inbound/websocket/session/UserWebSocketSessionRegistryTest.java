package me.moirai.storyengine.infrastructure.inbound.websocket.session;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.WebSocketSession;

import me.moirai.storyengine.common.enums.Role;
import me.moirai.storyengine.common.security.authentication.MoiraiPrincipal;

class UserWebSocketSessionRegistryTest {

    private static final Long USER_ID = 1L;
    private static final Long OTHER_USER_ID = 2L;

    private final UserWebSocketSessionRegistry registry = new UserWebSocketSessionRegistry();
    private final WebSocketHandler handler = registry.decorate(mock(WebSocketHandler.class));

    @Test
    void shouldCloseOnlyTheSessionsOfTheGivenUser() throws Exception {

        // given
        var first = openSessionOf(USER_ID);
        var second = openSessionOf(USER_ID);
        var other = openSessionOf(OTHER_USER_ID);

        // when
        registry.closeAll(USER_ID, CloseStatus.POLICY_VIOLATION);

        // then
        verify(first).close(CloseStatus.POLICY_VIOLATION);
        verify(second).close(CloseStatus.POLICY_VIOLATION);
        verify(other, never()).close(any());
    }

    @Test
    void shouldForgetSessionsThatAreAlreadyClosed() throws Exception {

        // given
        var session = openSessionOf(USER_ID);
        handler.afterConnectionClosed(session, CloseStatus.NORMAL);

        // when
        registry.closeAll(USER_ID, CloseStatus.POLICY_VIOLATION);

        // then
        verify(session, never()).close(any());
    }

    @Test
    void shouldCloseTheRemainingSessionsWhenOneFails() throws Exception {

        // given
        var failing = openSessionOf(USER_ID);
        var healthy = openSessionOf(USER_ID);
        doThrow(new IOException("broken pipe")).when(failing).close(any());

        // when
        registry.closeAll(USER_ID, CloseStatus.POLICY_VIOLATION);

        // then
        verify(healthy).close(CloseStatus.POLICY_VIOLATION);
    }

    private WebSocketSession openSessionOf(Long userId) throws Exception {

        var principal = new MoiraiPrincipal(
                UUID.randomUUID(), userId, "alice", "token", "refresh", Role.PLAYER, null);
        var session = mock(WebSocketSession.class);

        when(session.getPrincipal()).thenReturn(new UsernamePasswordAuthenticationToken(principal, null));
        handler.afterConnectionEstablished(session);

        return session;
    }
}
