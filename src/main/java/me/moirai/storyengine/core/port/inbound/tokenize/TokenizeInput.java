package me.moirai.storyengine.core.port.inbound.tokenize;

import es.thalesalv.commons.cqs.query.Query;

public record TokenizeInput(String input) implements Query<TokenizeResult> {
}
