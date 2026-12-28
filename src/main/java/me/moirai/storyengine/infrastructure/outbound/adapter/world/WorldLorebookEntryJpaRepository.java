package me.moirai.storyengine.infrastructure.outbound.adapter.world;

import org.springframework.data.jpa.repository.JpaRepository;

import me.moirai.storyengine.core.domain.world.WorldLorebookEntry;

public interface WorldLorebookEntryJpaRepository
        extends JpaRepository<WorldLorebookEntry, Long> {
}
