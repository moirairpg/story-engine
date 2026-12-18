package me.moirai.storyengine.infrastructure.event.user;

import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.socket.CloseStatus;

import me.moirai.storyengine.core.domain.userdetails.UserDeactivatedEvent;
import me.moirai.storyengine.core.domain.userdetails.UserFixture;
import me.moirai.storyengine.infrastructure.inbound.websocket.session.UserWebSocketSessionRegistry;

@ExtendWith(MockitoExtension.class)
public class UserEventListenerTest {

    @Mock
    private UserWebSocketSessionRegistry sessionRegistry;

    @InjectMocks
    private UserEventListener listener;

    @Test
    public void shouldCloseEverySessionOfTheUserWhenTheyAreDeactivated() {

        // given
        var user = UserFixture.playerWithId();
        user.communicateUserDeactivated();
        var event = (UserDeactivatedEvent) user.drainEvents().getFirst();

        // when
        listener.onUserDeactivated(event);

        // then
        verify(sessionRegistry).closeAll(UserFixture.NUMERIC_ID, CloseStatus.POLICY_VIOLATION);
    }
}
