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
import me.moirai.storyengine.infrastructure.security.authorization.user.UpdateUsersActiveStateAuthorizer;

@ExtendWith(MockitoExtension.class)
class UpdateUsersActiveStateAuthorizerTest {

    @Mock
    private AuthenticatedUserProvider authenticatedUserProvider;

    @InjectMocks
    private UpdateUsersActiveStateAuthorizer authorizer;

    @Test
    void shouldReturnUpdateUsersActiveStateOperation() {

        assertThat(authorizer.getOperation()).isEqualTo(AuthorizationOperation.UPDATE_USERS_ACTIVE_STATE);
    }

    @Test
    void shouldAuthorizeWhenRequesterIsAdmin() {

        // Given
        var context = contextWith(principalWith(Role.ADMIN));

        // When
        var result = authorizer.authorize(context);

        // Then
        assertThat(result).isTrue();
    }

    @Test
    void shouldDenyWhenRequesterIsPlayer() {

        // Given
        var context = contextWith(principalWith(Role.PLAYER));

        // When
        var result = authorizer.authorize(context);

        // Then
        assertThat(result).isFalse();
    }

    private MoiraiPrincipal principalWith(Role role) {
        return new MoiraiPrincipal(
                UUID.randomUUID(),
                1L,
                "user",
                "token",
                "refresh",
                role,
                null);
    }

    private AuthorizationContext contextWith(MoiraiPrincipal principal) {
        when(authenticatedUserProvider.getAuthenticatedUser()).thenReturn(principal);
        return new AuthorizationContext(Map.of());
    }
}
