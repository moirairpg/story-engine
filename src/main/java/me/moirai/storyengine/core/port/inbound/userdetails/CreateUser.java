package me.moirai.storyengine.core.port.inbound.userdetails;

import es.thalesalv.commons.cqs.command.Command;

public record CreateUser(
        String discordToken,
        String username,
        String displayName) implements Command<Void> {
}
