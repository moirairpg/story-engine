package me.moirai.storyengine.common.exception;

import es.thalesalv.commons.core.exception.AuthenticationFailedException;

public class AccountDeactivatedException extends AuthenticationFailedException {

    public AccountDeactivatedException(String responseMessage) {
        super(responseMessage);
    }
}
