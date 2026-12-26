package me.moirai.storyengine.core.port.inbound.adventure;

import java.util.UUID;

import es.thalesalv.commons.cqs.command.Command;

public record UpdateAdventureLorebookEntry(
        UUID entryId,
        UUID adventureId,
        String name,
        String description)
        implements Command<AdventureLorebookEntryDetails> {
}
