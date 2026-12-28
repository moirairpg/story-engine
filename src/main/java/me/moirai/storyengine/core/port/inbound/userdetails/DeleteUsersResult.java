package me.moirai.storyengine.core.port.inbound.userdetails;

import java.util.List;

import es.thalesalv.commons.core.util.Functions;

public record DeleteUsersResult(List<String> failedUsernames) {

    public DeleteUsersResult {
        failedUsernames = Functions.mapOrDefault(failedUsernames, List.of(), List::copyOf);
    }
}
