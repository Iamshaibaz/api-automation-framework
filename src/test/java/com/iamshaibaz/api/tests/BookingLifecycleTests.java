package com.iamshaibaz.api.tests;

import com.iamshaibaz.api.models.Booking;
import com.iamshaibaz.api.models.BookingDates;
import com.iamshaibaz.api.utils.TestDataFactory;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Part 1.2 — Booking lifecycle: create, retrieve, full update (PUT),
 * partial update (PATCH), and delete. Each test is self-contained: it creates
 * its own data and the base class tears it down.
 */
@DisplayName("Booking lifecycle")
class BookingLifecycleTests extends BaseApiTest {

    private String token;

    @BeforeEach
    void authenticate() {
        token = authClient.getToken();
    }

    @Test
    @DisplayName("CREATE returns the booking and a server-assigned id")
    void createBooking() {
        Booking booking = TestDataFactory.validBooking();

        Response response = bookingClient.create(booking);

        response.then().statusCode(200);
        int id = response.path("bookingid");
        track(id);

        assertThat(id).isPositive();
        assertThat((String) response.path("booking.firstname")).isEqualTo(booking.getFirstname());
        assertThat((String) response.path("booking.lastname")).isEqualTo(booking.getLastname());
    }

    @Test
    @DisplayName("GET by id returns the exact booking that was created")
    void retrieveBooking() {
        Booking booking = TestDataFactory.validBooking();
        int id = createBookingAndTrack(booking);

        Booking fetched = bookingClient.getById(id)
                .then().statusCode(200)
                .extract().as(Booking.class);

        // Full round-trip: what we created is what we get back.
        assertThat(fetched).isEqualTo(booking);
    }

    @Test
    @DisplayName("PUT replaces all fields of an existing booking")
    void fullUpdateBooking() {
        int id = createBookingAndTrack(TestDataFactory.validBooking());

        Booking replacement = Booking.builder()
                .firstname("Updated")
                .lastname("Person")
                .totalprice(999)
                .depositpaid(false)
                .bookingdates(new BookingDates("2025-01-01", "2025-01-10"))
                .additionalneeds("Dinner")
                .build();

        Booking updated = bookingClient.update(id, replacement, token)
                .then().statusCode(200)
                .extract().as(Booking.class);

        assertThat(updated).isEqualTo(replacement);

        // Confirm persistence with a fresh GET.
        Booking refetched = bookingClient.getById(id).then().statusCode(200).extract().as(Booking.class);
        assertThat(refetched).isEqualTo(replacement);
    }

    @Test
    @DisplayName("PATCH updates only the supplied fields, leaving the rest intact")
    void partialUpdateBooking() {
        Booking original = TestDataFactory.validBooking();
        int id = createBookingAndTrack(original);

        Booking patch = Booking.builder()
                .firstname("Patched")
                .totalprice(1)
                .build();

        Booking patched = bookingClient.partialUpdate(id, patch, token)
                .then().statusCode(200)
                .extract().as(Booking.class);

        // Changed fields reflect the patch...
        assertThat(patched.getFirstname()).isEqualTo("Patched");
        assertThat(patched.getTotalprice()).isEqualTo(1);
        // ...untouched fields keep their original values.
        assertThat(patched.getLastname()).isEqualTo(original.getLastname());
        assertThat(patched.getBookingdates()).isEqualTo(original.getBookingdates());
        assertThat(patched.getAdditionalneeds()).isEqualTo(original.getAdditionalneeds());
    }

    @Test
    @DisplayName("DELETE removes the booking; subsequent GET returns 404")
    void deleteBooking() {
        int id = createBookingAndTrack(TestDataFactory.validBooking());

        bookingClient.delete(id, token).then().statusCode(201); // Restful Booker returns 201 on delete
        untrack(id);

        bookingClient.getById(id).then().statusCode(404);
    }
}
