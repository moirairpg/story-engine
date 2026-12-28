package me.moirai.storyengine.infrastructure.security.authorization.notification;

import org.springframework.stereotype.Component;

import es.thalesalv.commons.authorization.AuthorizationContext;
import me.moirai.storyengine.common.enums.Role;
import me.moirai.storyengine.common.security.authentication.AuthenticatedUserProvider;
import me.moirai.storyengine.common.security.authorization.AuthorizationOperation;
import me.moirai.storyengine.common.security.authorization.MoiraiOperationAuthorizer;

@Component
public class ManageNotificationAuthorizer implements MoiraiOperationAuthorizer {

    private final AuthenticatedUserProvider authenticatedUserProvider;

    public ManageNotificationAuthorizer(AuthenticatedUserProvider authenticatedUserProvider) {
        this.authenticatedUserProvider = authenticatedUserProvider;
    }

    @Override
    public String getOperation() {
        return AuthorizationOperation.MANAGE_NOTIFICATION;
    }

    @Override
    public boolean authorize(AuthorizationContext context) {
        return authenticatedUserProvider.getAuthenticatedUser().role().equals(Role.ADMIN);
    }
}
