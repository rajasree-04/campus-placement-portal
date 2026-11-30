package com.placement.portal.observability;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.*;

class RequestCorrelationFilterTest {
    private final RequestCorrelationFilter filter = new RequestCorrelationFilter();

    @Test
    void generatesUuidAndIgnoresUntrustedClientId() throws Exception {
        var request = new MockHttpServletRequest("GET", "/api/jobs");
        request.addHeader("X-Request-ID", "attacker\nAuthorization: Bearer secret");
        var response = new MockHttpServletResponse();
        filter.doFilter(request, response, new MockFilterChain());
        String actual = response.getHeader("X-Request-ID");
        assertNotNull(actual);
        assertDoesNotThrow(() -> UUID.fromString(actual));
        assertNotEquals("attacker\nAuthorization: Bearer secret", actual);
        assertNull(MDC.get("requestId"), "MDC must be cleaned after request");
    }

    @Test
    void differentRequestsReceiveDifferentIds() throws Exception {
        var one = new MockHttpServletResponse();
        var two = new MockHttpServletResponse();
        filter.doFilter(new MockHttpServletRequest("GET", "/api/jobs"), one, new MockFilterChain());
        filter.doFilter(new MockHttpServletRequest("GET", "/api/jobs"), two, new MockFilterChain());
        assertNotEquals(one.getHeader("X-Request-ID"), two.getHeader("X-Request-ID"));
    }

    @Test
    void correlationHeaderIsAssignedBeforeDownstreamFilter() throws Exception {
        var request = new MockHttpServletRequest("POST", "/api/auth/login");
        var response = new MockHttpServletResponse();
        filter.doFilter(request, response, (req, res) -> {
            assertNotNull(((MockHttpServletResponse) res).getHeader("X-Request-ID"));
            ((MockHttpServletResponse) res).setStatus(401);
        });
        assertEquals(401, response.getStatus());
        assertNull(MDC.get("requestId"));
    }
}
