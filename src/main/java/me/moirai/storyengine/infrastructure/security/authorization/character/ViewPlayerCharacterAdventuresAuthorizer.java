package me.moirai.storyengine.infrastructure.security.authorization.character;

import org.springframework.stereotype.Component;

import es.thalesalv.commons.authorization.AuthorizationContext;
import me.moirai.storyengine.common.security.authentication.AuthenticatedUserProvider;
import me.moirai.storyengine.common.security.authorization.AuthorizationOperation;
import me.moirai.storyengine.common.security.authorization.MoiraiOperationAuthorizer;
import me.moirai.storyengine.core.port.outbound.character.PlayerCharacterReader;

@Component
public class ViewPlayerCharacterAdventuresAuthorizer implements MoiraiOperationAuthorizer {

    private final PlayerCharacterReader reader;
    private final AuthenticatedUserProvider authenticatedUserProvider;

    public ViewPlayerCharacterAdventuresAuthorizer(
            PlayerCharacterReader reader,
            AuthenticatedUserProvider authenticatedUserProvider) {

        this.reader = reader;
        this.authenticatedUserProvider = authenticatedUserProvider;
    }

    @Override
    public String getOperation() {
        return AuthorizationOperation.VIEW_PLAYER_CHARACTER_ADVENTURES;
    }

    @Override
    public boolean authorize(AuthorizationContext context) {

        var characterId = context.getFieldAsUuid("characterId");
        var principal = authenticatedUserProvider.getAuthenticatedUser();

        if (principal.isAdmin()) {
            return true;
        }

        return reader.getOwnerUsername(characterId)
                .map(ownerUsername -> ownerUsername.equals(principal.username()))
                .orElse(false);
    }
}
