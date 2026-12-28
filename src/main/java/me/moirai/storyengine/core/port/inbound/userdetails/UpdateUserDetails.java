package me.moirai.storyengine.core.port.inbound.userdetails;

import es.thalesalv.commons.cqs.command.Command;

public record UpdateUserDetails(
        String username,
        String displayName,
        String bio) implements Command<Void> {
}
