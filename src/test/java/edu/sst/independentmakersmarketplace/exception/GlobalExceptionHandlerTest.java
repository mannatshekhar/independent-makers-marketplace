package edu.sst.independentmakersmarketplace.exception;

import edu.sst.independentmakersmarketplace.dto.ErrorResponse;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void catchAllReturnsSafe500WithoutLeakingDetails() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/profiles");
        Exception unexpected = new IllegalStateException("secret internal detail: db password=hunter2");

        ResponseEntity<ErrorResponse> response = handler.catchAll(unexpected, request);

        assertEquals(500, response.getStatusCode().value());
        ErrorResponse body = response.getBody();
        assertNotNull(body);
        assertEquals(500, body.status());
        assertEquals("Internal server error", body.message());
        assertEquals("/api/profiles", body.path());
        assertTrue(body.errors().isEmpty());
    }
}