package me.moirai.storyengine.common.domain;

import es.thalesalv.commons.core.exception.BusinessException;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public record Narrator(
        @Column(name = "narrator_name") String narratorName,
        @Column(name = "narrator_personality") String narratorPersonality) {

    public Narrator {
        if (narratorPersonality == null && narratorName != null) {
            throw new BusinessException(
                    "Narrator name cannot be set without a personality");
        }

        if (narratorPersonality != null && narratorName == null) {
            narratorName = "Narrator";
        }
    }
}
