package me.moirai.storyengine.core.port.inbound.notification;

import java.util.UUID;

import es.thalesalv.commons.cqs.query.Query;
import me.moirai.storyengine.common.dto.PaginatedResult;
import me.moirai.storyengine.common.enums.SortDirection;
import me.moirai.storyengine.common.enums.NotificationLevel;
import me.moirai.storyengine.common.enums.NotificationType;

public record SearchNotifications(
        NotificationType type,
        NotificationLevel level,
        UUID receiverId,
        NotificationSortField sortingField,
        SortDirection direction,
        Integer page,
        Integer size)
        implements Query<PaginatedResult<NotificationSummary>> {
}
