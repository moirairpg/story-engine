package me.moirai.storyengine.core.domain.userdetails;

import me.moirai.storyengine.common.domain.DomainEvent;

public final class UserDeactivatedEvent implements DomainEvent {

    private final Long userId;

    UserDeactivatedEvent(Long userId) {
        this.userId = userId;
    }

    public Long getUserId() {
        return userId;
    }
}
