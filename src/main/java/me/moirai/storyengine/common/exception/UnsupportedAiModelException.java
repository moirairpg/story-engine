package me.moirai.storyengine.common.exception;

import es.thalesalv.commons.core.exception.BusinessException;

public class UnsupportedAiModelException extends BusinessException {

    public UnsupportedAiModelException(String message) {

        super(message);
    }
}
