package me.moirai.storyengine.infrastructure.security.authorization.world;

import static me.moirai.storyengine.common.enums.Role.ADMIN;
import static me.moirai.storyengine.common.enums.Visibility.PUBLIC;

import org.springframework.stereotype.Component;

import es.thalesalv.commons.authorization.AuthorizationContext;
import me.moirai.storyengine.common.security.authentication.AuthenticatedUserProvider;
import me.moirai.storyengine.common.security.authentication.MoiraiPrincipal;
import me.moirai.storyengine.common.security.authorization.AuthorizationOperation;
import me.moirai.storyengine.common.security.authorization.MoiraiOperationAuthorizer;
import me.moirai.storyengine.core.port.inbound.AssetPermissionsData;
import me.moirai.storyengine.core.port.outbound.world.WorldAuthorizationReader;

@Component
public class ViewWorldAuthorizer implements MoiraiOperationAuthorizer {

    private final WorldAuthorizationReader reader;
    private final AuthenticatedUserProvider authenticatedUserProvider;

    public ViewWorldAuthorizer(
            WorldAuthorizationReader reader,
            AuthenticatedUserProvider authenticatedUserProvider) {

        this.reader = reader;
        this.authenticatedUserProvider = authenticatedUserProvider;
    }

    @Override
    public String getOperation() {
        return AuthorizationOperation.VIEW_WORLD;
    }

    @Override
    public boolean authorize(AuthorizationContext context) {

        var worldId = context.getFieldAsUuid("worldId");
        var principal = authenticatedUserProvider.getAuthenticatedUser();

        return reader.getAuthorizationData(worldId)
                .map(authData -> canRead(authData, principal))
                .orElse(false);
    }

    private boolean canRead(AssetPermissionsData authData, MoiraiPrincipal principal) {
        return authData.visibility() == PUBLIC
                || authData.ownerId().equals(principal.publicId())
                || authData.readers().contains(principal.publicId())
                || authData.writers().contains(principal.publicId())
                || principal.role() == ADMIN;
    }
}
