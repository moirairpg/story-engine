package me.moirai.storyengine.core.port.inbound.userdetails;

public record AuthenticateUserResult(
        String accessToken,
        Long expiresIn,
        String refreshToken,
        String scope,
        String tokenType,
        boolean isRegistered,
        boolean isActive) {
}
