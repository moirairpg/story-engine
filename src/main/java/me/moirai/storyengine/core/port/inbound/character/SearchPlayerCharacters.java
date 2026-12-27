package me.moirai.storyengine.core.port.inbound.character;

import es.thalesalv.commons.cqs.query.Query;
import es.thalesalv.commons.psqlutils.PaginatedResult;
import es.thalesalv.commons.psqlutils.SortDirection;
import me.moirai.storyengine.common.enums.CharacterClass;
import me.moirai.storyengine.common.enums.PlayerCharacterSortField;

public record SearchPlayerCharacters(
        String name,
        CharacterClass characterClass,
        PlayerCharacterSortField sortingField,
        SortDirection direction,
        Integer page,
        Integer size,
        Long requesterId)
        implements Query<PaginatedResult<PlayerCharacterSummary>> {
}