package me.moirai.storyengine.core.port.inbound.adventure;

import java.util.List;
import java.util.UUID;

import es.thalesalv.commons.core.util.Functions;
import es.thalesalv.commons.cqs.command.Command;

public record InviteUserToAdventure(
        UUID adventureId,
        List<String> inviteeUsernames,
        Long requesterId)
        implements Command<InviteUserToAdventureResult> {

    public InviteUserToAdventure {
        inviteeUsernames = Functions.mapOrDefault(inviteeUsernames, List.of(), List::copyOf);
    }
}
