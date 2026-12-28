package me.moirai.storyengine.common.security.authentication;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import es.thalesalv.commons.core.exception.AuthenticationFailedException;
import me.moirai.storyengine.common.enums.Role;

@ExtendWith(MockitoExtension.class)
class AuthenticatedUserProviderTest {

    @InjectMocks
    private AuthenticatedUserProvider authenticatedUserProvider;

    @AfterEach
    void tearDown() {
        MoiraiSecurityContext.clear();
    }

    @Test
    void shouldReturnThePrincipalFromMoiraiSecurityContextWhenAUserIsAuthenticated() {

        // Given
        var principal = new MoiraiPrincipal(
                UUID.randomUUID(), 1L, "caller", "token", "refresh", Role.PLAYER, null);
        MoiraiSecurityContext.set(principal);

        // When
        var result = authenticatedUserProvider.getAuthenticatedUser();

        // Then
        assertThat(result).isSameAs(principal);
    }

    @Test
    void shouldThrowAuthenticationFailedWhenNoUserIsAuthenticated() {

        // Then
        assertThatExceptionOfType(AuthenticationFailedException.class)
                .isThrownBy(() -> authenticatedUserProvider.getAuthenticatedUser())
                .withMessage("No authenticated principal available for authorization");
    }
}
