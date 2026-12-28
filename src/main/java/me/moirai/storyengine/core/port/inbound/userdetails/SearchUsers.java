package me.moirai.storyengine.core.port.inbound.userdetails;

import java.time.Instant;

import es.thalesalv.commons.cqs.query.Query;
import es.thalesalv.commons.psqlutils.PaginatedResult;
import es.thalesalv.commons.psqlutils.SortDirection;
import me.moirai.storyengine.common.enums.Role;

public record SearchUsers(
        String username,
        String displayName,
        Role role,
        Boolean isActive,
        Instant registeredFrom,
        Instant registeredTo,
        UserSortField sortingField,
        SortDirection direction,
        Integer page,
        Integer size)
        implements Query<PaginatedResult<UserSummary>> {
}
