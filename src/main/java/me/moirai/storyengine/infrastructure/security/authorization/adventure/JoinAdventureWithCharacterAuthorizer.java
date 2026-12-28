package me.moirai.storyengine.infrastructure.security.authorization.adventure;

import java.util.UUID;

import org.springframework.stereotype.Component;

import es.thalesalv.commons.authorization.AuthorizationContext;
import me.moirai.storyengine.common.enums.InvitationStatus;
import me.moirai.storyengine.common.security.authentication.AuthenticatedUserProvider;
import me.moirai.storyengine.common.security.authentication.MoiraiPrincipal;
import me.moirai.storyengine.common.security.authorization.AuthorizationOperation;
import me.moirai.storyengine.common.security.authorization.MoiraiOperationAuthorizer;
import me.moirai.storyengine.core.port.outbound.adventure.InvitationReader;
import me.moirai.storyengine.core.port.outbound.character.PlayerCharacterReader;

@Component
public class JoinAdventureWithCharacterAuthorizer implements MoiraiOperationAuthorizer {

    private final InvitationReader invitationReader;
    private final PlayerCharacterReader playerCharacterReader;
    private final AuthenticatedUserProvider authenticatedUserProvider;

    public JoinAdventureWithCharacterAuthorizer(
            InvitationReader invitationReader,
            PlayerCharacterReader playerCharacterReader,
            AuthenticatedUserProvider authenticatedUserProvider) {

        this.invitationReader = invitationReader;
        this.playerCharacterReader = playerCharacterReader;
        this.authenticatedUserProvider = authenticatedUserProvider;
    }

    @Override
    public String getOperation() {
        return AuthorizationOperation.JOIN_ADVENTURE_WITH_CHARACTER;
    }

    @Override
    public boolean authorize(AuthorizationContext context) {

        var invitationId = context.getFieldAsUuid("invitationId");
        var playerCharacterId = context.getFieldAsUuid("playerCharacterId");
        var principal = authenticatedUserProvider.getAuthenticatedUser();

        return isPendingRecipient(invitationId, principal) && ownsCharacter(playerCharacterId, principal);
    }

    private boolean isPendingRecipient(UUID invitationId, MoiraiPrincipal principal) {

        return invitationReader.getByPublicId(invitationId)
                .map(invitation -> invitation.recipientUsername().equals(principal.username())
                        && invitation.status() == InvitationStatus.PENDING)
                .orElse(false);
    }

    private boolean ownsCharacter(UUID playerCharacterId, MoiraiPrincipal principal) {

        return playerCharacterReader.getOwnerUsername(playerCharacterId)
                .map(ownerUsername -> ownerUsername.equals(principal.username()))
                .orElse(false);
    }
}
