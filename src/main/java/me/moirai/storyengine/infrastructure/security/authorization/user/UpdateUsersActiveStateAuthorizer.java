package me.moirai.storyengine.infrastructure.security.authorization.user;

import org.springframework.stereotype.Component;

import es.thalesalv.commons.authorization.AuthorizationContext;
import me.moirai.storyengine.common.security.authentication.AuthenticatedUserProvider;
import me.moirai.storyengine.common.security.authorization.AuthorizationOperation;
import me.moirai.storyengine.common.security.authorization.MoiraiOperationAuthorizer;

@Component
public class UpdateUsersActiveStateAuthorizer implements MoiraiOperationAuthorizer {

    private final AuthenticatedUserProvider authenticatedUserProvider;

    public UpdateUsersActiveStateAuthorizer(AuthenticatedUserProvider authenticatedUserProvider) {
        this.authenticatedUserProvider = authenticatedUserProvider;
    }

    @Override
    public String getOperation() {
        return AuthorizationOperation.UPDATE_USERS_ACTIVE_STATE;
    }

    @Override
    public boolean authorize(AuthorizationContext context) {
        return authenticatedUserProvider.getAuthenticatedUser().isAdmin();
    }
}
