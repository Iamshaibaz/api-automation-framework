package com.iamshaibaz.api.clients;

import com.iamshaibaz.api.config.ConfigManager;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

/**
 * Centralized Rest Assured request specification.
 *
 * <p>One place to set the base URI, default headers, timeouts, and logging so
 * individual clients/tests stay focused on behaviour, not plumbing. Logging is
 * {@code ifValidationFails} by default to keep passing runs quiet but give full
 * request/response detail on failure.
 */
public final class Specs {

    private Specs() {
    }

    public static RequestSpecification request() {
        int timeout = ConfigManager.httpTimeoutMs();

        RestAssuredConfig config = RestAssuredConfig.config()
                .httpClient(HttpClientConfig.httpClientConfig()
                        .setParam("http.connection.timeout", timeout)
                        .setParam("http.socket.timeout", timeout));

        return new RequestSpecBuilder()
                .setBaseUri(ConfigManager.baseUri())
                // Set Accept to exactly "application/json". Rest Assured's ContentType.JSON
                // expands Accept to a multi-value list (json, javascript, text/json) which the
                // Restful Booker /booking endpoint rejects with a 418 "I'm a teapot".
                .addHeader("Accept", "application/json")
                .setContentType(ContentType.JSON)
                .setConfig(config)
                .addFilter(new RequestLoggingFilter())
                .addFilter(new ResponseLoggingFilter())
                .build();
    }
}
