package me.moirai.storyengine.core.port.inbound.userdetails;

import java.util.List;

import es.thalesalv.commons.core.util.Functions;
import me.moirai.storyengine.common.cqs.command.Command;

public record UpdateUsersActiveState(
        List<String> usernames,
        boolean isActive,
        String requesterUsername) implements Command<Void> {

    public UpdateUsersActiveState {
        usernames = Functions.mapOrDefault(usernames, List.of(), List::copyOf);
    }
}
