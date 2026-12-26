package me.moirai.storyengine.core.port.inbound.userdetails;

import es.thalesalv.commons.cqs.command.Command;

public record AuthenticateUser(
        String authenticationCode,
        String redirectUri) implements Command<AuthenticateUserResult> {
}
