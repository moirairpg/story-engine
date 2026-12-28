package me.moirai.storyengine.infrastructure.security.authorization.character;

import java.util.UUID;

import org.springframework.stereotype.Component;

import es.thalesalv.commons.authorization.AuthorizationContext;
import me.moirai.storyengine.common.enums.Visibility;
import me.moirai.storyengine.common.security.authentication.AuthenticatedUserProvider;
import me.moirai.storyengine.common.security.authentication.MoiraiPrincipal;
import me.moirai.storyengine.common.security.authorization.AuthorizationOperation;
import me.moirai.storyengine.common.security.authorization.MoiraiOperationAuthorizer;
import me.moirai.storyengine.core.port.inbound.AssetPermissionsData;
import me.moirai.storyengine.core.port.outbound.character.PlayerCharacterReader;
import me.moirai.storyengine.core.port.outbound.character.PlayerCharacterPermissionsData;

@Component
public class ViewPlayerCharacterAuthorizer implements MoiraiOperationAuthorizer {

    private final PlayerCharacterReader reader;
    private final AuthenticatedUserProvider authenticatedUserProvider;

    public ViewPlayerCharacterAuthorizer(
            PlayerCharacterReader reader,
            AuthenticatedUserProvider authenticatedUserProvider) {

        this.reader = reader;
        this.authenticatedUserProvider = authenticatedUserProvider;
    }

    @Override
    public String getOperation() {
        return AuthorizationOperation.VIEW_PLAYER_CHARACTER;
    }

    @Override
    public boolean authorize(AuthorizationContext context) {

        var characterId = context.getFieldAsUuid("characterId");
        var principal = authenticatedUserProvider.getAuthenticatedUser();

        if (principal.isAdmin()) {
            return true;
        }

        return reader.getPermissions(characterId)
                .map(data -> isOwnerOrEnrolledAdventureMember(data, principal))
                .orElse(false);
    }

    private boolean isOwnerOrEnrolledAdventureMember(
            PlayerCharacterPermissionsData data,
            MoiraiPrincipal principal) {

        if (data.ownerUsername().equals(principal.username())) {
            return true;
        }

        return data.enrolledAdventurePermissions().stream()
                .anyMatch(permissions -> admitsCaller(permissions, principal.publicId()));
    }

    private boolean admitsCaller(AssetPermissionsData permissions, UUID callerPublicId) {

        return permissions.visibility() == Visibility.PUBLIC
                || permissions.ownerId().equals(callerPublicId)
                || permissions.writers().contains(callerPublicId)
                || permissions.readers().contains(callerPublicId);
    }
}
