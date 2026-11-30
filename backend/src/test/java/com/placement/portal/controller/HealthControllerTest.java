package com.placement.portal.controller;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class HealthControllerTest {
    @Test
    void healthReturnsUp() {
        HealthController controller = new HealthController();
        assertEquals("UP", controller.health().get("status"));
    }
}
