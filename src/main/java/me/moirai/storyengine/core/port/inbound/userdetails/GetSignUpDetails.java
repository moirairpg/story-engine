package me.moirai.storyengine.core.port.inbound.userdetails;

import es.thalesalv.commons.cqs.query.Query;

public record GetSignUpDetails(String discordToken) implements Query<SignUpDetailsResult> {
}
