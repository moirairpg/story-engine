package me.moirai.storyengine.infrastructure.security.authorization.adventure;

import static me.moirai.storyengine.common.enums.Role.ADMIN;
import static me.moirai.storyengine.common.enums.Visibility.PUBLIC;

import org.springframework.stereotype.Component;

import es.thalesalv.commons.authorization.AuthorizationContext;
import me.moirai.storyengine.common.security.authentication.AuthenticatedUserProvider;
import me.moirai.storyengine.common.security.authentication.MoiraiPrincipal;
import me.moirai.storyengine.common.security.authorization.AuthorizationOperation;
import me.moirai.storyengine.common.security.authorization.MoiraiOperationAuthorizer;
import me.moirai.storyengine.core.port.inbound.AssetPermissionsData;
import me.moirai.storyengine.core.port.outbound.adventure.AdventureAuthorizationReader;

@Component
public class ViewAdventureAuthorizer implements MoiraiOperationAuthorizer {

    private final AdventureAuthorizationReader reader;
    private final AuthenticatedUserProvider authenticatedUserProvider;

    public ViewAdventureAuthorizer(
            AdventureAuthorizationReader reader,
            AuthenticatedUserProvider authenticatedUserProvider) {

        this.reader = reader;
        this.authenticatedUserProvider = authenticatedUserProvider;
    }

    @Override
    public String getOperation() {
        return AuthorizationOperation.VIEW_ADVENTURE;
    }

    @Override
    public boolean authorize(AuthorizationContext context) {

        var adventureId = context.getFieldAsUuid("adventureId");
        var principal = authenticatedUserProvider.getAuthenticatedUser();

        return reader.getAuthorizationData(adventureId)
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
