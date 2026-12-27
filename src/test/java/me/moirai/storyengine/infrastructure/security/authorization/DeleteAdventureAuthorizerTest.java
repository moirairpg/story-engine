package me.moirai.storyengine.infrastructure.security.authorization;

import static org.assertj.core.api.Assertions.assertThat;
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
import me.moirai.storyengine.common.enums.Visibility;
import me.moirai.storyengine.common.enums.Role;
import me.moirai.storyengine.common.security.authentication.AuthenticatedUserProvider;
import me.moirai.storyengine.common.security.authentication.MoiraiPrincipal;
import me.moirai.storyengine.common.security.authorization.AuthorizationOperation;
import me.moirai.storyengine.core.domain.adventure.AdventureFixture;
import me.moirai.storyengine.core.port.inbound.AssetPermissionsData;
import me.moirai.storyengine.core.port.outbound.adventure.AdventureAuthorizationReader;
import me.moirai.storyengine.infrastructure.security.authorization.adventure.DeleteAdventureAuthorizer;

@ExtendWith(MockitoExtension.class)
class DeleteAdventureAuthorizerTest {

    private static final UUID OWNER_UUID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID WRITER_UUID = UUID.fromString("00000000-0000-0000-0000-000000000002");

    @Mock
    private AdventureAuthorizationReader reader;

    @Mock
    private AuthenticatedUserProvider authenticatedUserProvider;

    @InjectMocks
    private DeleteAdventureAuthorizer authorizer;

    @Test
    void shouldReturnDeleteAdventureOperation() {

        assertThat(authorizer.getOperation()).isEqualTo(AuthorizationOperation.DELETE_ADVENTURE);
    }

    @Test
    void shouldAuthorizeWhenRequesterIsOwner() {

        // given
        var adventureId = AdventureFixture.PUBLIC_ID;
        var authData = adventureWithPermissions();
        var principal = principalWithPublicId(OWNER_UUID);
        var context = contextWith(adventureId, principal);

        when(reader.getAuthorizationData(adventureId)).thenReturn(Optional.of(authData));

        // when
        var result = authorizer.authorize(context);

        // then
        assertThat(result).isTrue();
    }

    @Test
    void shouldDenyWhenRequesterIsAllowedToWrite() {

        // given
        var adventureId = AdventureFixture.PUBLIC_ID;
        var authData = adventureWithPermissions();
        var principal = principalWithPublicId(WRITER_UUID);
        var context = contextWith(adventureId, principal);

        when(reader.getAuthorizationData(adventureId)).thenReturn(Optional.of(authData));

        // when
        var result = authorizer.authorize(context);

        // then
        assertThat(result).isFalse();
    }

    @Test
    void shouldDenyWhenRequesterIsNotTheOwner() {

        // given
        var adventureId = AdventureFixture.PUBLIC_ID;
        var authData = adventureNoPermissions();
        var principal = principalWithPublicId(UUID.randomUUID());
        var context = contextWith(adventureId, principal);

        when(reader.getAuthorizationData(adventureId)).thenReturn(Optional.of(authData));

        // when
        var result = authorizer.authorize(context);

        // then
        assertThat(result).isFalse();
    }

    @Test
    void shouldAuthorizeWhenRequesterIsAdmin() {

        // given
        var adventureId = AdventureFixture.PUBLIC_ID;
        var authData = adventureNoPermissions();
        var principal = adminWithPublicId(UUID.randomUUID());
        var context = contextWith(adventureId, principal);

        when(reader.getAuthorizationData(adventureId)).thenReturn(Optional.of(authData));

        // when
        var result = authorizer.authorize(context);

        // then
        assertThat(result).isTrue();
    }

    @Test
    void shouldDenyWhenAdventureNotFound() {

        // given
        var adventureId = UUID.randomUUID();
        var principal = principalWithPublicId(UUID.randomUUID());
        var context = contextWith(adventureId, principal);

        when(reader.getAuthorizationData(adventureId)).thenReturn(Optional.empty());

        // when
        var result = authorizer.authorize(context);

        // then
        assertThat(result).isFalse();
    }

    private AssetPermissionsData adventureWithPermissions() {
        return new AssetPermissionsData(OWNER_UUID, List.of(WRITER_UUID), List.of(), Visibility.PUBLIC);
    }

    private AssetPermissionsData adventureNoPermissions() {
        return new AssetPermissionsData(OWNER_UUID, List.of(), List.of(), Visibility.PRIVATE);
    }

    private MoiraiPrincipal principalWithPublicId(UUID publicId) {
        return new MoiraiPrincipal(
                publicId,
                1L,
                "user",
                "token",
                "refresh",
                null,
                null);
    }

    private MoiraiPrincipal adminWithPublicId(UUID publicId) {
        return new MoiraiPrincipal(
                publicId,
                1L,
                "user",
                "token",
                "refresh",
                Role.ADMIN,
                null);
    }

    private AuthorizationContext contextWith(UUID adventureId, MoiraiPrincipal principal) {
        when(authenticatedUserProvider.getAuthenticatedUser()).thenReturn(principal);
        return new AuthorizationContext(Map.of("adventureId", adventureId));
    }
}
