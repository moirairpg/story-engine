package me.moirai.storyengine.core.port.inbound.notification;

import java.util.List;

import es.thalesalv.commons.cqs.query.Query;

public record GetActiveBroadcastNotifications(String username) implements Query<List<NotificationDetails>> {
}
