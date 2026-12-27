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
public class InviteToAdventureAuthorizer implements MoiraiOperationAuthorizer {

    private final AdventureAuthorizationReader reader;
    private final AuthenticatedUserProvider authenticatedUserProvider;

    public InviteToAdventureAuthorizer(
            AdventureAuthorizationReader reader,
            AuthenticatedUserProvider authenticatedUserProvider) {

        this.reader = reader;
        this.authenticatedUserProvider = authenticatedUserProvider;
    }

    @Override
    public String getOperation() {
        return AuthorizationOperation.INVITE_TO_ADVENTURE;
    }

    @Override
    public boolean authorize(AuthorizationContext context) {

        var principal = authenticatedUserProvider.getAuthenticatedUser();

        if (principal.isAdmin()) {
            return true;
        }

        var adventureId = context.getFieldAsUuid("adventureId");

        return reader.getAuthorizationData(adventureId)
                .map(authData -> canInvite(authData, principal))
                .orElse(false);
    }

    private boolean canInvite(AssetPermissionsData authData, MoiraiPrincipal principal) {
        return authData.ownerId().equals(principal.publicId())
                || authData.writers().contains(principal.publicId());
    }
}
