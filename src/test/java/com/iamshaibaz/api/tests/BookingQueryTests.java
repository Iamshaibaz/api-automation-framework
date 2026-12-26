package com.iamshaibaz.api.tests;

import com.iamshaibaz.api.models.Booking;
import com.iamshaibaz.api.utils.TestDataFactory;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Part 1.3 — Querying: filter bookings by name and by date.
 */
@DisplayName("Booking queries")
class BookingQueryTests extends BaseApiTest {

    @Test
    @DisplayName("Filter by firstname + lastname returns the matching booking id")
    void filterByName() {
        String firstname = TestDataFactory.uniqueFirstName();
        String lastname = "Filterby";
        int id = createBookingAndTrack(TestDataFactory.bookingFor(firstname, lastname));

        Response response = bookingClient.getAll(Map.of(
                "firstname", firstname,
                "lastname", lastname));

        response.then().statusCode(200);
        List<Integer> ids = response.path("bookingid");
        assertThat(ids).contains(id);
    }

    @Test
    @DisplayName("Filter by check-in/check-out date range includes a booking in range")
    void filterByDate() {
        Booking booking = TestDataFactory.validBooking();
        int id = createBookingAndTrack(booking);

        // checkin is "yesterday-or-before", checkout "tomorrow-or-after" relative to
        // the booking, so our record must fall inside the window.
        Response response = bookingClient.getAll(Map.of(
                "checkin", "2000-01-01",
                "checkout", "2100-01-01"));

        response.then().statusCode(200);
        List<Integer> ids = response.path("bookingid");
        assertThat(ids).contains(id);
    }

    @Test
    @DisplayName("Unfiltered GET returns a non-empty list of booking ids")
    void getAllBookings() {
        createBookingAndTrack(TestDataFactory.validBooking());

        List<Integer> ids = bookingClient.getAll()
                .then().statusCode(200)
                .extract().path("bookingid");

        assertThat(ids).isNotEmpty();
    }
}
