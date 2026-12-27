package me.moirai.storyengine.common.security.authentication;

import java.util.Optional;

import org.springframework.stereotype.Component;

import es.thalesalv.commons.core.exception.AuthenticationFailedException;

@Component
public class AuthenticatedUserProvider {

    private static final String NO_PRINCIPAL = "No authenticated principal available for authorization";

    public MoiraiPrincipal getAuthenticatedUser() {

        return Optional.ofNullable(MoiraiSecurityContext.getAuthenticatedUser())
                .orElseThrow(() -> new AuthenticationFailedException(NO_PRINCIPAL));
    }
}
