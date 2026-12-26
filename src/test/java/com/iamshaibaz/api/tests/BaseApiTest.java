package com.iamshaibaz.api.tests;

import com.iamshaibaz.api.clients.AuthClient;
import com.iamshaibaz.api.clients.BookingClient;
import com.iamshaibaz.api.models.Booking;
import io.restassured.RestAssured;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Shared setup for the API tests.
 *
 * <p>Responsibilities:
 * <ul>
 *   <li>Configure Rest Assured once (JSON object mapping, fail-fast logging).</li>
 *   <li>Expose ready-to-use clients.</li>
 *   <li>Track bookings created during a test and tear them down afterwards so the
 *       suite leaves the shared demo API clean and every test stays independent.</li>
 * </ul>
 */
public abstract class BaseApiTest {

    protected final AuthClient authClient = new AuthClient();
    protected final BookingClient bookingClient = new BookingClient();

    /** Booking ids created by the current test, cleaned up after it finishes. */
    private final Deque<Integer> createdBookingIds = new ArrayDeque<>();

    @BeforeAll
    static void globalSetup() {
        // Surface useful failures rather than swallowing them.
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    /**
     * Creates a booking via the API and registers it for automatic cleanup.
     * Returns the new booking id.
     */
    protected int createBookingAndTrack(Booking booking) {
        int id = bookingClient.create(booking)
                .then().statusCode(200)
                .extract().path("bookingid");
        createdBookingIds.push(id);
        return id;
    }

    /** Lets a test mark an id it created elsewhere for cleanup. */
    protected void track(int bookingId) {
        createdBookingIds.push(bookingId);
    }

    /** A test that deletes a booking itself can deregister it. */
    protected void untrack(int bookingId) {
        createdBookingIds.remove(bookingId);
    }

    @AfterEach
    void cleanup() {
        if (createdBookingIds.isEmpty()) {
            return;
        }
        String token;
        try {
            token = authClient.getToken();
        } catch (RuntimeException e) {
            // Without a token we can't clean up; the API resets every ~10 min anyway.
            createdBookingIds.clear();
            return;
        }
        while (!createdBookingIds.isEmpty()) {
            int id = createdBookingIds.pop();
            try {
                bookingClient.delete(id, token);
            } catch (RuntimeException ignored) {
                // Best-effort cleanup — never fail a test because teardown hiccuped.
            }
        }
    }
}
