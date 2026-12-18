package me.moirai.storyengine.core.domain.userdetails;

import me.moirai.storyengine.common.domain.DomainEvent;

public final class UserReactivatedEvent implements DomainEvent {

    private final Long userId;

    UserReactivatedEvent(Long userId) {
        this.userId = userId;
    }

    public Long getUserId() {
        return userId;
    }
}
