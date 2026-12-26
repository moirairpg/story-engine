package me.moirai.storyengine.core.port.inbound.character;

import es.thalesalv.commons.cqs.query.Query;

public record GetCharacterSkills() implements Query<CharacterSkillsResult> {
}
