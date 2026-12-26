package com.iamshaibaz.api.clients;

import com.iamshaibaz.api.config.ConfigManager;
import com.iamshaibaz.api.models.AuthCredentials;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

/**
 * Thin wrapper over the {@code /auth} endpoint.
 */
public class AuthClient {

    private static final String AUTH_PATH = "/auth";

    /** Returns the raw response so negative tests can assert on it. */
    public Response createTokenResponse(AuthCredentials credentials) {
        return given()
                .spec(Specs.request())
                .body(credentials)
                .when()
                .post(AUTH_PATH);
    }

    /**
     * Obtains a valid token using the configured admin credentials.
     * Fails fast if the API does not return one.
     */
    public String getToken() {
        Response response = createTokenResponse(
                new AuthCredentials(ConfigManager.authUsername(), ConfigManager.authPassword()));
        String token = response.then().statusCode(200).extract().path("token");
        if (token == null || token.isBlank()) {
            throw new IllegalStateException("Auth succeeded but no token was returned: " + response.asString());
        }
        return token;
    }
}
