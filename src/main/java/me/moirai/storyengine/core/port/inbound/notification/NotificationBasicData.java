package me.moirai.storyengine.core.port.inbound.notification;

import java.util.Collections;
import java.util.List;

import es.thalesalv.commons.core.util.Functions;
import me.moirai.storyengine.common.enums.NotificationType;

public record NotificationBasicData(
        List<String> targetUsernames,
        NotificationType type) {

    public NotificationBasicData {
        targetUsernames = Functions.mapOrDefault(targetUsernames, List.of(), Collections::unmodifiableList);
    }
}
