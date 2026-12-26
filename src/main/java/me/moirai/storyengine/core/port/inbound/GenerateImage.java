package me.moirai.storyengine.core.port.inbound;

import es.thalesalv.commons.cqs.command.Command;

public record GenerateImage(String prompt) implements Command<byte[]> {
}
