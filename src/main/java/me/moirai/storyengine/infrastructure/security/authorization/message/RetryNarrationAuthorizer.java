package me.moirai.storyengine.infrastructure.security.authorization.message;

import org.springframework.stereotype.Component;

import es.thalesalv.commons.authorization.AuthorizationContext;
import me.moirai.storyengine.common.security.authentication.AuthenticatedUserProvider;
import me.moirai.storyengine.common.security.authorization.AuthorizationOperation;
import me.moirai.storyengine.common.security.authorization.MoiraiOperationAuthorizer;
import me.moirai.storyengine.core.port.outbound.adventure.AdventureAuthorizationReader;
import me.moirai.storyengine.core.port.outbound.adventure.AdventureReader;
import me.moirai.storyengine.core.port.outbound.message.MessageAuthorizationReader;

@Component
public class RetryNarrationAuthorizer implements MoiraiOperationAuthorizer {

    private final AdventureAuthorizationReader adventureAuthorizationReader;
    private final AdventureReader adventureReader;
    private final MessageAuthorizationReader messageAuthorizationReader;
    private final AuthenticatedUserProvider authenticatedUserProvider;

    public RetryNarrationAuthorizer(
            AdventureAuthorizationReader adventureAuthorizationReader,
            AdventureReader adventureReader,
            MessageAuthorizationReader messageAuthorizationReader,
            AuthenticatedUserProvider authenticatedUserProvider) {

        this.adventureAuthorizationReader = adventureAuthorizationReader;
        this.adventureReader = adventureReader;
        this.messageAuthorizationReader = messageAuthorizationReader;
        this.authenticatedUserProvider = authenticatedUserProvider;
    }

    @Override
    public String getOperation() {
        return AuthorizationOperation.RETRY_NARRATION;
    }

    @Override
    public boolean authorize(AuthorizationContext context) {

        var adventureId = context.getFieldAsUuid("adventureId");
        var principal = authenticatedUserProvider.getAuthenticatedUser();

        if (!adventureReader.getEnrolledPlayerIds(adventureId).contains(principal.publicId())) {
            return false;
        }

        var authorizationData = adventureAuthorizationReader.getAuthorizationData(adventureId);

        if (authorizationData.isEmpty()) {
            return false;
        }

        if (canManage(authorizationData.get(), principal)) {
            return true;
        }

        return messageAuthorizationReader.getLastPlayerMessage(adventureId)
                .map(lastPlayerMessage -> principal.publicId().equals(lastPlayerMessage.authorId()))
                .orElse(false);
    }
}
