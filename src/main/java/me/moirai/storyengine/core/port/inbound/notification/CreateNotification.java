package me.moirai.storyengine.core.port.inbound.notification;

import java.util.List;
import java.util.Map;

import es.thalesalv.commons.cqs.command.Command;
import me.moirai.storyengine.common.enums.NotificationLevel;
import me.moirai.storyengine.common.enums.NotificationType;

public record CreateNotification(
        String message,
        NotificationType type,
        NotificationLevel level,
        List<String> targetUsernames,
        boolean isInteractable,
        Map<String, Object> metadata)
        implements Command<NotificationDetails> {
}
