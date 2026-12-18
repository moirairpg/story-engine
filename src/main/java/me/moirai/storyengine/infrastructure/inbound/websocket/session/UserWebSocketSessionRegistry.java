package me.moirai.storyengine.infrastructure.inbound.websocket.session;

import java.io.IOException;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.WebSocketHandlerDecorator;
import org.springframework.web.socket.handler.WebSocketHandlerDecoratorFactory;

import me.moirai.storyengine.common.security.authentication.MoiraiPrincipal;
import me.moirai.storyengine.common.util.Functions;

@Component
public class UserWebSocketSessionRegistry implements WebSocketHandlerDecoratorFactory {

    private static final Logger LOG = LoggerFactory.getLogger(UserWebSocketSessionRegistry.class);
    private static final String CLOSE_FAILED = "A WebSocket session could not be closed";

    private final Map<Long, Set<WebSocketSession>> sessionsByUserId = new ConcurrentHashMap<>();

    @Override
    public WebSocketHandler decorate(WebSocketHandler handler) {

        return new WebSocketHandlerDecorator(handler) {

            @Override
            public void afterConnectionEstablished(WebSocketSession session) throws Exception {

                register(session);
                super.afterConnectionEstablished(session);
            }

            @Override
            public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {

                unregister(session);
                super.afterConnectionClosed(session, status);
            }
        };
    }

    public void closeAll(Long userId, CloseStatus status) {
        sessionsByUserId.getOrDefault(userId, Set.of()).forEach(session -> close(session, status));
    }

    private void close(WebSocketSession session, CloseStatus status) {

        try {
            session.close(status);
        } catch (IOException e) {
            LOG.warn(CLOSE_FAILED, e);
        }
    }

    private void register(WebSocketSession session) {

        userIdOf(session).ifPresent(userId -> sessionsByUserId.compute(userId, (_, sessions) -> {
            var openSessions = Functions.mapOrDefault(
                    sessions, ConcurrentHashMap.<WebSocketSession>newKeySet(), Function.identity());

            openSessions.add(session);

            return openSessions;
        }));
    }

    private void unregister(WebSocketSession session) {

        userIdOf(session).ifPresent(userId -> sessionsByUserId.computeIfPresent(userId, (_, sessions) -> {
            sessions.remove(session);

            return sessions.isEmpty() ? null : sessions;
        }));
    }

    private Optional<Long> userIdOf(WebSocketSession session) {

        if (session.getPrincipal() instanceof Authentication authentication
                && authentication.getPrincipal() instanceof MoiraiPrincipal principal) {

            return Optional.of(principal.id());
        }

        return Optional.empty();
    }
}
