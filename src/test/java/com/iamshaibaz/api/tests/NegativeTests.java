package com.iamshaibaz.api.tests;

import com.iamshaibaz.api.models.Booking;
import com.iamshaibaz.api.utils.TestDataFactory;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Part 1.4 — Negative cases. The goal is to think adversarially: what happens at
 * the edges, with bad auth, bad ids, and malformed input?
 */
@DisplayName("Negative / adversarial cases")
class NegativeTests extends BaseApiTest {

    @Test
    @DisplayName("PUT without a token is rejected (403 Forbidden)")
    void updateWithoutTokenIsForbidden() {
        int id = createBookingAndTrack(TestDataFactory.validBooking());

        bookingClient.updateWithoutAuth(id, TestDataFactory.validBooking())
                .then().statusCode(403);
    }

    @Test
    @DisplayName("PUT with an invalid token is rejected")
    void updateWithInvalidTokenIsForbidden() {
        int id = createBookingAndTrack(TestDataFactory.validBooking());

        bookingClient.update(id, TestDataFactory.validBooking(), "definitely-not-a-real-token")
                .then().statusCode(403);
    }

    @Test
    @DisplayName("GET of a non-existent booking id returns 404")
    void getMissingBookingReturns404() {
        bookingClient.getById(99_999_999).then().statusCode(404);
    }

    @Test
    @DisplayName("DELETE of a non-existent booking id does not return success 2xx")
    void deleteMissingBookingIsNotSuccessful() {
        String token = authClient.getToken();
        int status = bookingClient.delete(99_999_999, token).statusCode();
        // Restful Booker returns 405 for an unknown id on delete; assert it's not a success.
        assertThat(status).isNotIn(200, 201, 202, 203, 204);
    }

    @Test
    @DisplayName("POST with a malformed JSON body is rejected (not a 2xx create)")
    void createWithMalformedBodyIsRejected() {
        int status = bookingClient
                .createRaw("{ this is : not valid json", ContentType.JSON)
                .statusCode();
        assertThat(status).isNotIn(200, 201, 202, 203, 204);
    }

    @Test
    @DisplayName("POST missing required fields does not silently succeed with a valid booking")
    void createWithMissingFields() {
        // Only a first name — no dates, price, etc.
        Booking incomplete = Booking.builder().firstname("OnlyName").build();
        int status = bookingClient.create(incomplete).statusCode();
        // Documented adversarial check: a booking with no dates/price/etc. should not be
        // accepted as a valid create. Restful Booker returns a 5xx here rather than a 400.
        assertThat(status).isNotIn(200, 201, 202, 203, 204);
    }
}
