package me.moirai.storyengine.core.port.inbound.userdetails;

import es.thalesalv.commons.cqs.command.Command;

public record UpdateUserUsername(String username, String newUsername) implements Command<Void> {
}
