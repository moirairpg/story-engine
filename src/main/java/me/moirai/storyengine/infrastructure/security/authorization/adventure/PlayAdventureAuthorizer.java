package me.moirai.storyengine.infrastructure.security.authorization.adventure;

import org.springframework.stereotype.Component;

import es.thalesalv.commons.authorization.AuthorizationContext;
import me.moirai.storyengine.common.security.authentication.AuthenticatedUserProvider;
import me.moirai.storyengine.common.security.authorization.AuthorizationOperation;
import me.moirai.storyengine.common.security.authorization.MoiraiOperationAuthorizer;
import me.moirai.storyengine.core.port.outbound.adventure.AdventureReader;

@Component
public class PlayAdventureAuthorizer implements MoiraiOperationAuthorizer {

    private final AdventureReader reader;
    private final AuthenticatedUserProvider authenticatedUserProvider;

    public PlayAdventureAuthorizer(
            AdventureReader reader,
            AuthenticatedUserProvider authenticatedUserProvider) {

        this.reader = reader;
        this.authenticatedUserProvider = authenticatedUserProvider;
    }

    @Override
    public String getOperation() {
        return AuthorizationOperation.PLAY_ADVENTURE;
    }

    @Override
    public boolean authorize(AuthorizationContext context) {

        var principal = authenticatedUserProvider.getAuthenticatedUser();
        var adventureId = context.getFieldAsUuid("adventureId");

        return reader.getEnrolledPlayerIds(adventureId).contains(principal.publicId());
    }
}