package me.moirai.storyengine.infrastructure.security.authorization.adventure;

import org.springframework.stereotype.Component;

import es.thalesalv.commons.authorization.AuthorizationContext;
import me.moirai.storyengine.common.enums.InvitationStatus;
import me.moirai.storyengine.common.security.authentication.AuthenticatedUserProvider;
import me.moirai.storyengine.common.security.authorization.AuthorizationOperation;
import me.moirai.storyengine.common.security.authorization.MoiraiOperationAuthorizer;
import me.moirai.storyengine.core.port.outbound.adventure.InvitationReader;

@Component
public class DeclineAdventureInvitationAuthorizer implements MoiraiOperationAuthorizer {

    private final InvitationReader invitationReader;
    private final AuthenticatedUserProvider authenticatedUserProvider;

    public DeclineAdventureInvitationAuthorizer(
            InvitationReader invitationReader,
            AuthenticatedUserProvider authenticatedUserProvider) {

        this.invitationReader = invitationReader;
        this.authenticatedUserProvider = authenticatedUserProvider;
    }

    @Override
    public String getOperation() {
        return AuthorizationOperation.DECLINE_ADVENTURE_INVITATION;
    }

    @Override
    public boolean authorize(AuthorizationContext context) {

        var invitationId = context.getFieldAsUuid("invitationId");
        var principal = authenticatedUserProvider.getAuthenticatedUser();

        return invitationReader.getByPublicId(invitationId)
                .map(invitation -> invitation.recipientUsername().equals(principal.username())
                        && invitation.status() == InvitationStatus.PENDING)
                .orElse(false);
    }
}
