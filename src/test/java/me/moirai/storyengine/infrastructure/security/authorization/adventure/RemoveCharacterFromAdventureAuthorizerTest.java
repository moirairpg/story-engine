package me.moirai.storyengine.infrastructure.security.authorization.adventure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import es.thalesalv.commons.authorization.AuthorizationContext;
import me.moirai.storyengine.common.enums.Role;
import me.moirai.storyengine.common.enums.Visibility;
import me.moirai.storyengine.common.security.authentication.AuthenticatedUserProvider;
import me.moirai.storyengine.common.security.authentication.MoiraiPrincipal;
import me.moirai.storyengine.core.port.inbound.AssetPermissionsData;
import me.moirai.storyengine.core.port.outbound.adventure.AdventureAuthorizationReader;
import me.moirai.storyengine.core.port.outbound.character.PlayerCharacterReader;

@ExtendWith(MockitoExtension.class)
public class RemoveCharacterFromAdventureAuthorizerTest {

    private static final UUID ADVENTURE_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID CALLER_ID = UUID.fromString("00000000-0000-0000-0000-000000000002");
    private static final UUID STRANGER_ID = UUID.fromString("00000000-0000-0000-0000-000000000003");
    private static final UUID CHARACTER_ID = UUID.fromString("00000000-0000-0000-0000-000000000004");

    @Mock
    private AdventureAuthorizationReader reader;

    @Mock
    private PlayerCharacterReader playerCharacterReader;

    @Mock
    private AuthenticatedUserProvider authenticatedUserProvider;

    @InjectMocks
    private RemoveCharacterFromAdventureAuthorizer authorizer;

    @Test
    void shouldAuthorizeAdminWithoutHittingTheReader() {

        // when
        var isAuthorized = authorizer.authorize(contextWith(principal(Role.ADMIN)));

        // then
        assertThat(isAuthorized).isTrue();
        verifyNoInteractions(reader);
    }

    @Test
    void shouldAuthorizeTheOwner() {

        // given
        when(reader.getAuthorizationData(any()))
                .thenReturn(Optional.of(new AssetPermissionsData(CALLER_ID, List.of(), List.of(), Visibility.PRIVATE)));

        // when
        var isAuthorized = authorizer.authorize(contextWith(principal(Role.PLAYER)));

        // then
        assertThat(isAuthorized).isTrue();
    }

    @Test
    void shouldAuthorizeAWriter() {

        // given
        when(reader.getAuthorizationData(any()))
                .thenReturn(Optional.of(new AssetPermissionsData(STRANGER_ID, List.of(CALLER_ID), List.of(), Visibility.PRIVATE)));

        // when
        var isAuthorized = authorizer.authorize(contextWith(principal(Role.PLAYER)));

        // then
        assertThat(isAuthorized).isTrue();
    }

    @Test
    void shouldNotAuthorizeAReader() {

        // given
        when(reader.getAuthorizationData(any()))
                .thenReturn(Optional.of(new AssetPermissionsData(STRANGER_ID, List.of(), List.of(CALLER_ID), Visibility.PRIVATE)));

        // when
        var isAuthorized = authorizer.authorize(contextWith(principal(Role.PLAYER)));

        // then
        assertThat(isAuthorized).isFalse();
    }

    @Test
    void shouldNotAuthorizeANonMember() {

        // given
        when(reader.getAuthorizationData(any()))
                .thenReturn(Optional.of(new AssetPermissionsData(STRANGER_ID, List.of(), List.of(), Visibility.PUBLIC)));

        // when
        var isAuthorized = authorizer.authorize(contextWith(principal(Role.PLAYER)));

        // then
        assertThat(isAuthorized).isFalse();
    }

    @Test
    void shouldAuthorizeTheCharactersOwnerRemovingTheirOwnCharacter() {

        // given
        when(reader.getAuthorizationData(any()))
                .thenReturn(Optional.of(new AssetPermissionsData(STRANGER_ID, List.of(), List.of(), Visibility.PRIVATE)));
        when(playerCharacterReader.getOwnerUsername(any())).thenReturn(Optional.of("caller"));

        // when
        var isAuthorized = authorizer.authorize(contextWith(principal(Role.PLAYER)));

        // then
        assertThat(isAuthorized).isTrue();
    }

    @Test
    void shouldNotAuthorizeWhenAdventureIsNotFound() {

        // given
        when(reader.getAuthorizationData(any())).thenReturn(Optional.empty());

        // when
        var isAuthorized = authorizer.authorize(contextWith(principal(Role.PLAYER)));

        // then
        assertThat(isAuthorized).isFalse();
        verifyNoInteractions(playerCharacterReader);
    }

    private MoiraiPrincipal principal(Role role) {
        return new MoiraiPrincipal(
                CALLER_ID, 1L, "caller", "token", "refresh", role, null);
    }

    private AuthorizationContext contextWith(MoiraiPrincipal principal) {
        when(authenticatedUserProvider.getAuthenticatedUser()).thenReturn(principal);
        return new AuthorizationContext(Map.of("adventureId", ADVENTURE_ID, "playerCharacterId", CHARACTER_ID));
    }
}
