package me.moirai.storyengine.infrastructure.event.user;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.socket.CloseStatus;

import me.moirai.storyengine.core.domain.userdetails.UserDeactivatedEvent;
import me.moirai.storyengine.infrastructure.inbound.websocket.session.UserWebSocketSessionRegistry;

@Component
public class UserEventListener {

    private final UserWebSocketSessionRegistry sessionRegistry;

    public UserEventListener(UserWebSocketSessionRegistry sessionRegistry) {
        this.sessionRegistry = sessionRegistry;
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onUserDeactivated(UserDeactivatedEvent event) {
        sessionRegistry.closeAll(event.getUserId(), CloseStatus.POLICY_VIOLATION);
    }
}
