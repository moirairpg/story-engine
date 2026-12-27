package me.moirai.storyengine.infrastructure.security.authorization.adventure;

import org.springframework.stereotype.Component;

import es.thalesalv.commons.authorization.AuthorizationContext;
import me.moirai.storyengine.common.security.authentication.AuthenticatedUserProvider;
import me.moirai.storyengine.common.security.authentication.MoiraiPrincipal;
import me.moirai.storyengine.common.security.authorization.AuthorizationOperation;
import me.moirai.storyengine.common.security.authorization.MoiraiOperationAuthorizer;
import me.moirai.storyengine.core.port.inbound.AssetPermissionsData;
import me.moirai.storyengine.core.port.outbound.adventure.AdventureAuthorizationReader;

@Component
public class ManageAdventurePermissionsAuthorizer implements MoiraiOperationAuthorizer {

    private final AdventureAuthorizationReader reader;
    private final AuthenticatedUserProvider authenticatedUserProvider;

    public ManageAdventurePermissionsAuthorizer(
            AdventureAuthorizationReader reader,
            AuthenticatedUserProvider authenticatedUserProvider) {

        this.reader = reader;
        this.authenticatedUserProvider = authenticatedUserProvider;
    }

    @Override
    public String getOperation() {
        return AuthorizationOperation.MANAGE_ADVENTURE_PERMISSIONS;
    }

    @Override
    public boolean authorize(AuthorizationContext context) {

        var adventureId = context.getFieldAsUuid("adventureId");
        var principal = authenticatedUserProvider.getAuthenticatedUser();

        return reader.getAuthorizationData(adventureId)
                .map(authData -> isOwner(authData, principal))
                .orElse(false);
    }

    private boolean isOwner(AssetPermissionsData authorizationData, MoiraiPrincipal principal) {
        return authorizationData.ownerId().equals(principal.publicId())
                || principal.isAdmin();
    }
}
