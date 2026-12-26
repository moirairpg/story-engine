package me.moirai.storyengine.core.port.inbound.model;

import java.util.List;

import es.thalesalv.commons.cqs.query.Query;

public record SearchModels(
        String modelToSearch,
        String tokenLimit)
        implements Query<List<AiModelResult>> {

}
