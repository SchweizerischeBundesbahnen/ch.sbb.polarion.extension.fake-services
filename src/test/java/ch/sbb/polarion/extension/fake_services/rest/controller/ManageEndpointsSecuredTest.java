package ch.sbb.polarion.extension.fake_services.rest.controller;

import ch.sbb.polarion.extension.generic.rest.filter.Secured;
import jakarta.ws.rs.Path;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * The faked endpoints are called the way the real service is called, with its own credentials and not with a
 * Polarion token, so only the management endpoints, which the test harness calls, can ask for a token.
 */
class ManageEndpointsSecuredTest {

    private static final String MANAGE_PREFIX = "/manage";

    @ParameterizedTest
    @ValueSource(classes = {OpenTextApiController.class, WebhookApiController.class})
    void onlyManageEndpointsAreSecured(Class<?> controllerClass) {
        assertFalse(controllerClass.isAnnotationPresent(Secured.class));

        List<Method> endpoints = Arrays.stream(controllerClass.getDeclaredMethods())
                .filter(method -> method.isAnnotationPresent(Path.class))
                .toList();
        assertFalse(endpoints.isEmpty());

        for (Method endpoint : endpoints) {
            boolean manage = endpoint.getAnnotation(Path.class).value().startsWith(MANAGE_PREFIX);
            assertEquals(manage, endpoint.isAnnotationPresent(Secured.class), endpoint.getName());
        }
    }
}
