package com.iamshaibaz.api.clients;

import com.iamshaibaz.api.models.Booking;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import java.util.Map;

import static io.restassured.RestAssured.given;

/**
 * All interactions with the {@code /booking} resource.
 *
 * <p>Mutating calls (PUT/PATCH/DELETE) require auth. Restful Booker accepts the
 * token either as a {@code Cookie: token=...} header or Basic auth; we use the
 * cookie form. Each method returns the raw {@link Response} so the test layer
 * owns all assertions — keeping the client reusable for both happy-path and
 * negative scenarios.
 */
public class BookingClient {

    private static final String BOOKING = "/booking";
    private static final String BOOKING_BY_ID = "/booking/{id}";

    public Response create(Booking booking) {
        return given()
                .spec(Specs.request())
                .body(booking)
                .when()
                .post(BOOKING);
    }

    public Response getById(int id) {
        return given()
                .spec(Specs.request())
                .pathParam("id", id)
                .when()
                .get(BOOKING_BY_ID);
    }

    /** Returns the list of booking ids, optionally filtered by query params. */
    public Response getAll(Map<String, ?> queryParams) {
        return given()
                .spec(Specs.request())
                .queryParams(queryParams)
                .when()
                .get(BOOKING);
    }

    public Response getAll() {
        return given()
                .spec(Specs.request())
                .when()
                .get(BOOKING);
    }

    public Response update(int id, Booking booking, String token) {
        return given()
                .spec(Specs.request())
                .cookie("token", token)
                .pathParam("id", id)
                .body(booking)
                .when()
                .put(BOOKING_BY_ID);
    }

    public Response partialUpdate(int id, Booking partial, String token) {
        return given()
                .spec(Specs.request())
                .cookie("token", token)
                .pathParam("id", id)
                .body(partial)
                .when()
                .patch(BOOKING_BY_ID);
    }

    public Response delete(int id, String token) {
        return given()
                .spec(Specs.request())
                .cookie("token", token)
                .pathParam("id", id)
                .when()
                .delete(BOOKING_BY_ID);
    }

    /** Update attempt with no/invalid auth — used by negative tests. */
    public Response updateWithoutAuth(int id, Booking booking) {
        return given()
                .spec(Specs.request())
                .pathParam("id", id)
                .body(booking)
                .when()
                .put(BOOKING_BY_ID);
    }

    /** Convenience for sending a deliberately malformed body. */
    public Response createRaw(String rawBody, ContentType contentType) {
        return given()
                .spec(Specs.request())
                .contentType(contentType)
                .body(rawBody)
                .when()
                .post(BOOKING);
    }
}
