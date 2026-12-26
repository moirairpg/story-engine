package me.moirai.storyengine.core.port.inbound.message;

import java.util.UUID;

import es.thalesalv.commons.cqs.command.Command;

public record Retry(UUID adventureId)
        implements Command<Void> {
}
