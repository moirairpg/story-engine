package me.moirai.storyengine.infrastructure.security.authorization.user;

import org.springframework.stereotype.Component;

import es.thalesalv.commons.authorization.AuthorizationContext;
import me.moirai.storyengine.common.security.authentication.AuthenticatedUserProvider;
import me.moirai.storyengine.common.security.authorization.AuthorizationOperation;
import me.moirai.storyengine.common.security.authorization.MoiraiOperationAuthorizer;

@Component
public class UpdateUserAuthorizer implements MoiraiOperationAuthorizer {

    private final AuthenticatedUserProvider authenticatedUserProvider;

    public UpdateUserAuthorizer(AuthenticatedUserProvider authenticatedUserProvider) {
        this.authenticatedUserProvider = authenticatedUserProvider;
    }

    @Override
    public String getOperation() {
        return AuthorizationOperation.UPDATE_USER;
    }

    @Override
    public boolean authorize(AuthorizationContext context) {

        return authenticatedUserProvider.getAuthenticatedUser().isAdmin();
    }
}
