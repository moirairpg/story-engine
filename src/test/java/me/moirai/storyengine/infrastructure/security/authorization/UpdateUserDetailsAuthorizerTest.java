package me.moirai.storyengine.infrastructure.security.authorization;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import es.thalesalv.commons.authorization.AuthorizationContext;
import me.moirai.storyengine.common.enums.Role;
import me.moirai.storyengine.common.security.authentication.AuthenticatedUserProvider;
import me.moirai.storyengine.common.security.authentication.MoiraiPrincipal;
import me.moirai.storyengine.common.security.authorization.AuthorizationOperation;
import me.moirai.storyengine.infrastructure.security.authorization.user.UpdateUserDetailsAuthorizer;

@ExtendWith(MockitoExtension.class)
class UpdateUserDetailsAuthorizerTest {

    @Mock
    private AuthenticatedUserProvider authenticatedUserProvider;

    @InjectMocks
    private UpdateUserDetailsAuthorizer authorizer;

    @Test
    void shouldReturnUpdateUserDetailsOperation() {

        assertThat(authorizer.getOperation()).isEqualTo(AuthorizationOperation.UPDATE_USER_DETAILS);
    }

    @Test
    void shouldAuthorizeWhenRequesterUpdatesTheirOwnDetails() {

        // Given
        var context = contextWith("Merlin", principalWith("Merlin", Role.PLAYER));

        // When
        var result = authorizer.authorize(context);

        // Then
        assertThat(result).isTrue();
    }

    @Test
    void shouldAuthorizeWhenRequesterUpdatesTheirOwnDetailsInAnotherCase() {

        // Given
        var context = contextWith("mERLIN", principalWith("Merlin", Role.PLAYER));

        // When
        var result = authorizer.authorize(context);

        // Then
        assertThat(result).isTrue();
    }

    @Test
    void shouldAuthorizeWhenRequesterIsAdminActingOnAnotherAccount() {

        // Given
        var context = contextWith("someone.else", principalWith("merlin", Role.ADMIN));

        // When
        var result = authorizer.authorize(context);

        // Then
        assertThat(result).isTrue();
    }

    @Test
    void shouldDenyWhenRequesterIsPlayerActingOnAnotherAccount() {

        // Given
        var context = contextWith("someone.else", principalWith("merlin", Role.PLAYER));

        // When
        var result = authorizer.authorize(context);

        // Then
        assertThat(result).isFalse();
    }

    private MoiraiPrincipal principalWith(String username, Role role) {
        return new MoiraiPrincipal(
                UUID.randomUUID(),
                1L,
                username,
                "token",
                "refresh",
                role,
                null);
    }

    private AuthorizationContext contextWith(String username, MoiraiPrincipal principal) {
        when(authenticatedUserProvider.getAuthenticatedUser()).thenReturn(principal);
        return new AuthorizationContext(Map.of("username", username));
    }
}
