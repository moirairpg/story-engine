package me.moirai.storyengine.core.port.inbound.userdetails;

import es.thalesalv.commons.cqs.query.Query;

public record GetUserDetailsByUsername(String username) implements Query<UserDetailsResult> {
}
