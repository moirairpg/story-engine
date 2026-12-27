package me.moirai.storyengine.infrastructure.security.authorization.message;

import org.springframework.stereotype.Component;

import es.thalesalv.commons.authorization.AuthorizationContext;
import me.moirai.storyengine.common.security.authentication.AuthenticatedUserProvider;
import me.moirai.storyengine.common.security.authorization.AuthorizationOperation;
import me.moirai.storyengine.common.security.authorization.MoiraiOperationAuthorizer;
import me.moirai.storyengine.core.port.outbound.adventure.AdventureAuthorizationReader;
import me.moirai.storyengine.core.port.outbound.message.MessageAuthorizationReader;

@Component
public class EditMessageAndGenerateOutputAuthorizer implements MoiraiOperationAuthorizer {

    private final AdventureAuthorizationReader adventureAuthorizationReader;
    private final MessageAuthorizationReader messageAuthorizationReader;
    private final AuthenticatedUserProvider authenticatedUserProvider;

    public EditMessageAndGenerateOutputAuthorizer(
            AdventureAuthorizationReader adventureAuthorizationReader,
            MessageAuthorizationReader messageAuthorizationReader,
            AuthenticatedUserProvider authenticatedUserProvider) {

        this.adventureAuthorizationReader = adventureAuthorizationReader;
        this.messageAuthorizationReader = messageAuthorizationReader;
        this.authenticatedUserProvider = authenticatedUserProvider;
    }

    @Override
    public String getOperation() {
        return AuthorizationOperation.EDIT_MESSAGE_AND_GENERATE_OUTPUT;
    }

    @Override
    public boolean authorize(AuthorizationContext context) {

        var adventureId = context.getFieldAsUuid("adventureId");
        var messageId = context.getFieldAsUuid("messageId");
        var principal = authenticatedUserProvider.getAuthenticatedUser();
        var authorizationData = adventureAuthorizationReader.getAuthorizationData(adventureId);

        if (authorizationData.isEmpty()) {
            return false;
        }

        if (canManage(authorizationData.get(), principal)) {
            return true;
        }

        return messageAuthorizationReader.getLastPlayerMessage(adventureId)
                .filter(lastPlayerMessage -> lastPlayerMessage.messageId().equals(messageId))
                .map(lastPlayerMessage -> principal.publicId().equals(lastPlayerMessage.authorId()))
                .orElse(false);
    }
}
