package me.moirai.storyengine.core.port.inbound.message;

import java.util.UUID;

import es.thalesalv.commons.cqs.command.Command;

public record EditMessage(UUID adventureId, UUID messageId, String content) implements Command<Void> {
}
