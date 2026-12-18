package me.moirai.storyengine.common.security.authentication.filter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import jakarta.servlet.http.Cookie;
import me.moirai.storyengine.common.exception.AccountDeactivatedException;
import me.moirai.storyengine.common.exception.AuthenticationFailedException;
import me.moirai.storyengine.common.security.authentication.MoiraiCookie;
import me.moirai.storyengine.common.security.authentication.MoiraiUserDetailsService;
import me.moirai.storyengine.common.security.authentication.SessionRenewalService;
import me.moirai.storyengine.common.security.authentication.SessionTerminationService;

@ExtendWith(MockitoExtension.class)
class AuthenticationFilterTest {

    private static final String DEACTIVATED_HEADER = "X-Account-Deactivated";

    @Mock
    private MoiraiUserDetailsService userDetailsService;

    @Mock
    private SessionRenewalService sessionRenewalService;

    @Mock
    private SessionTerminationService sessionTerminationService;

    private AuthenticationFilter filter;
    private MockHttpServletRequest request;
    private MockHttpServletResponse response;
    private MockFilterChain filterChain;

    @BeforeEach
    void setUp() {

        filter = new AuthenticationFilter(
                new String[] { "/auth/signin/code" }, "/fail", "/logout",
                userDetailsService, sessionRenewalService, sessionTerminationService);

        request = new MockHttpServletRequest("GET", "/worlds");
        request.setCookies(new Cookie(MoiraiCookie.SESSION_COOKIE.getName(), "token"));
        response = new MockHttpServletResponse();
        filterChain = new MockFilterChain();
    }

    @Test
    void shouldAnswerUnauthorizedWithTheHeaderWhenTheAccountIsDeactivated() throws Exception {

        // given
        when(userDetailsService.loadUserByUsername(any()))
                .thenThrow(new AccountDeactivatedException("Deactivated user requested authentication"));

        // when
        filter.doFilter(request, response, filterChain);

        // then
        assertThat(response.getStatus()).isEqualTo(401);
        assertThat(response.getHeader(DEACTIVATED_HEADER)).isEqualTo("true");
        assertThat(filterChain.getRequest()).isNull();
        verify(sessionTerminationService).terminate("token", response);
    }

    @Test
    void shouldAnswerUnauthorizedWithoutTheHeaderWhenTheSessionIsOver() throws Exception {

        // given
        when(userDetailsService.loadUserByUsername(any()))
                .thenThrow(new AuthenticationFailedException("Invalid user requested authentication"));

        // when
        filter.doFilter(request, response, filterChain);

        // then
        assertThat(response.getStatus()).isEqualTo(401);
        assertThat(response.getHeader(DEACTIVATED_HEADER)).isNull();
        assertThat(filterChain.getRequest()).isNull();
        verifyNoInteractions(sessionTerminationService);
    }
}
