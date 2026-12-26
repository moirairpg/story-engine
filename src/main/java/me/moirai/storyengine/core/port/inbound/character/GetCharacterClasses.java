package me.moirai.storyengine.core.port.inbound.character;

import java.util.List;

import es.thalesalv.commons.cqs.query.Query;

public record GetCharacterClasses() implements Query<List<CharacterClassResult>> {
}
