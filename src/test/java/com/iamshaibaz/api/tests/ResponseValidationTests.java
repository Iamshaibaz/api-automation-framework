package com.iamshaibaz.api.tests;

import com.iamshaibaz.api.models.Booking;
import com.iamshaibaz.api.utils.TestDataFactory;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

/**
 * Part 1.5 — Response validation. We go beyond status codes:
 * <ul>
 *   <li>validate the response body against a JSON schema (structure + types);</li>
 *   <li>assert specific field values with Rest Assured matchers;</li>
 *   <li>confirm data round-trips — what we created is what we get back.</li>
 * </ul>
 */
@DisplayName("Response body validation")
class ResponseValidationTests extends BaseApiTest {

    @Test
    @DisplayName("Created booking response matches the booking JSON schema")
    void createResponseMatchesSchema() {
        Booking booking = TestDataFactory.validBooking();

        Response response = bookingClient.create(booking);
        int id = response.then().statusCode(200).extract().path("bookingid");
        track(id);

        // The full create response ({ bookingid, booking }) must conform to the schema.
        response.then().body(matchesJsonSchemaInClasspath("schemas/booking-response-schema.json"));
    }

    @Test
    @DisplayName("GET response matches schema and field-level matchers")
    void getResponseFieldValidation() {
        Booking booking = TestDataFactory.validBooking();
        int id = createBookingAndTrack(booking);

        bookingClient.getById(id).then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath("schemas/booking-schema.json"))
                .body("firstname", equalTo(booking.getFirstname()))
                .body("lastname", equalTo(booking.getLastname()))
                .body("totalprice", equalTo(booking.getTotalprice()))
                .body("depositpaid", equalTo(booking.getDepositpaid()))
                .body("bookingdates.checkin", notNullValue())
                .body("bookingdates.checkout", notNullValue());
    }

    @Test
    @DisplayName("Data round-trips: deserialized GET equals the created object")
    void dataRoundTrips() {
        Booking sent = TestDataFactory.validBooking();
        int id = createBookingAndTrack(sent);

        Booking received = bookingClient.getById(id)
                .then().statusCode(200)
                .extract().as(Booking.class);

        assertThat(received)
                .usingRecursiveComparison()
                .isEqualTo(sent);
    }
}
