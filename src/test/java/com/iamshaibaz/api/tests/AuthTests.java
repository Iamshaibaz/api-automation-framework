package com.iamshaibaz.api.tests;

import com.iamshaibaz.api.config.ConfigManager;
import com.iamshaibaz.api.models.AuthCredentials;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Part 1.1 — Auth: obtain a token and validate the endpoint's behaviour.
 */
@DisplayName("Auth endpoint")
class AuthTests extends BaseApiTest {

    @Test
    @DisplayName("Valid credentials return a non-empty token")
    void validCredentialsReturnToken() {
        Response response = authClient.createTokenResponse(
                new AuthCredentials(ConfigManager.authUsername(), ConfigManager.authPassword()));

        response.then().statusCode(200);
        String token = response.path("token");
        assertThat(token).as("auth token").isNotBlank();
    }

    @Test
    @DisplayName("Invalid credentials do not return a token")
    void invalidCredentialsReturnNoToken() {
        // Restful Booker quirk: returns 200 with a "reason" instead of a 401.
        // We assert on the contract as it actually behaves.
        Response response = authClient.createTokenResponse(
                new AuthCredentials("admin", "wrong-password"));

        response.then().statusCode(200);
        assertThat((String) response.path("token")).as("token for bad creds").isNull();
        assertThat((String) response.path("reason")).isEqualTo("Bad credentials");
    }
}
