package me.moirai.storyengine.common.exception;

public class AccountDeactivatedException extends AuthenticationFailedException {

    public AccountDeactivatedException(String responseMessage) {
        super(responseMessage);
    }
}
