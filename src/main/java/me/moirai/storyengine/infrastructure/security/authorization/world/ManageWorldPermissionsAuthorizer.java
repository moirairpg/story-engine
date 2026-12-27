package me.moirai.storyengine.infrastructure.security.authorization.world;

import org.springframework.stereotype.Component;

import es.thalesalv.commons.authorization.AuthorizationContext;
import me.moirai.storyengine.common.security.authentication.AuthenticatedUserProvider;
import me.moirai.storyengine.common.security.authentication.MoiraiPrincipal;
import me.moirai.storyengine.common.security.authorization.AuthorizationOperation;
import me.moirai.storyengine.common.security.authorization.MoiraiOperationAuthorizer;
import me.moirai.storyengine.core.port.inbound.AssetPermissionsData;
import me.moirai.storyengine.core.port.outbound.world.WorldAuthorizationReader;

@Component
public class ManageWorldPermissionsAuthorizer implements MoiraiOperationAuthorizer {

    private final WorldAuthorizationReader reader;
    private final AuthenticatedUserProvider authenticatedUserProvider;

    public ManageWorldPermissionsAuthorizer(
            WorldAuthorizationReader reader,
            AuthenticatedUserProvider authenticatedUserProvider) {

        this.reader = reader;
        this.authenticatedUserProvider = authenticatedUserProvider;
    }

    @Override
    public String getOperation() {
        return AuthorizationOperation.MANAGE_WORLD_PERMISSIONS;
    }

    @Override
    public boolean authorize(AuthorizationContext context) {

        var worldId = context.getFieldAsUuid("worldId");
        var principal = authenticatedUserProvider.getAuthenticatedUser();

        return reader.getAuthorizationData(worldId)
                .map(authData -> isOwner(authData, principal))
                .orElse(false);
    }

    private boolean isOwner(AssetPermissionsData authorizationData, MoiraiPrincipal principal) {
        return authorizationData.ownerId().equals(principal.publicId())
                || principal.isAdmin();
    }
}
