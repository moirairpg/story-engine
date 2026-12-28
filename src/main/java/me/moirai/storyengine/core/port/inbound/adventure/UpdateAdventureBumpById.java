package me.moirai.storyengine.core.port.inbound.adventure;

import java.util.UUID;

import es.thalesalv.commons.cqs.command.Command;

public record UpdateAdventureBumpById(
        String bump,
        int bumpFrequency,
        UUID adventureId)
        implements Command<Void> {
}