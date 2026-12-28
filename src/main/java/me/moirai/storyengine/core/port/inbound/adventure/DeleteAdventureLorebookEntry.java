package me.moirai.storyengine.core.port.inbound.adventure;

import java.util.UUID;

import es.thalesalv.commons.cqs.command.Command;

public record DeleteAdventureLorebookEntry(
        UUID entryId,
        UUID adventureId)
        implements Command<Void> {
}
