package me.moirai.storyengine.core.port.inbound.chronicle;

import java.util.UUID;

import es.thalesalv.commons.cqs.command.Command;

public record UpdateChronicle(UUID adventurePublicId) implements Command<Void> {
}
