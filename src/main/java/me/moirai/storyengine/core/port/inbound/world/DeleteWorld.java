package me.moirai.storyengine.core.port.inbound.world;

import java.util.UUID;

import es.thalesalv.commons.cqs.command.Command;

public record DeleteWorld(
        UUID worldId)
        implements Command<Void> {
}
