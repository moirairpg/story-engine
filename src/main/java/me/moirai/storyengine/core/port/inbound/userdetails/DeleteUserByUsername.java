package me.moirai.storyengine.core.port.inbound.userdetails;

import es.thalesalv.commons.cqs.command.Command;

public record DeleteUserByUsername(String username) implements Command<Void> {
}
