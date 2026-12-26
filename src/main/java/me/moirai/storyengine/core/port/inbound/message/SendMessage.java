package me.moirai.storyengine.core.port.inbound.message;

import java.util.UUID;

import es.thalesalv.commons.cqs.command.Command;

public record SendMessage(
        UUID adventureId,
        String content,
        String username,
        boolean generateNarration)
        implements Command<Void> {
}
