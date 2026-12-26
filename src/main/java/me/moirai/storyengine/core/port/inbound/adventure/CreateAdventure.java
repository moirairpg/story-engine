package me.moirai.storyengine.core.port.inbound.adventure;

import java.util.Set;
import java.util.UUID;

import es.thalesalv.commons.core.util.Functions;
import me.moirai.storyengine.common.cqs.command.Command;
import me.moirai.storyengine.common.dto.PermissionDto;
import me.moirai.storyengine.common.enums.Moderation;
import me.moirai.storyengine.common.enums.Visibility;

public record CreateAdventure(
        String name,
        String description,
        UUID worldId,
        String narratorName,
        String narratorPersonality,
        Visibility visibility,
        Moderation moderation,
        Boolean rpgMechanicsEnabled,
        String adventureStart,
        Set<AdventureLorebookEntryDetails> lorebookEntries,
        Double uiImagePositionX,
        Double uiImagePositionY,
        Set<PermissionDto> permissions,
        ModelConfigurationDto modelConfiguration,
        ContextAttributesDto contextAttributes)
        implements Command<AdventureDetails> {

    public CreateAdventure {
        permissions = Functions.mapOrDefault(permissions, Set.of(), Set::copyOf);
        lorebookEntries = Functions.mapOrDefault(lorebookEntries, Set.of(), Set::copyOf);
    }
}
