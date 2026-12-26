package com.iamshaibaz.api.utils;

import com.iamshaibaz.api.models.Booking;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Builds fresh, unique test data so every test is independent and order-free.
 *
 * <p>Names are suffixed with a random token to avoid collisions on the shared
 * public API (the data resets every ~10 minutes, but parallel/repeated runs
 * still need distinct records to filter on reliably).
 */
public final class TestDataFactory {

    private static final DateTimeFormatter ISO = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private TestDataFactory() {
    }

    /** A complete, valid booking with a unique first name. */
    public static Booking validBooking() {
        LocalDate checkin = LocalDate.now().plusDays(1);
        LocalDate checkout = checkin.plusDays(5);
        return Booking.builder()
                .firstname(uniqueFirstName())
                .lastname("Tester")
                .totalprice(ThreadLocalRandom.current().nextInt(100, 1000))
                .depositpaid(true)
                .bookingdates(checkin.format(ISO), checkout.format(ISO))
                .additionalneeds("Breakfast")
                .build();
    }

    /** A booking with caller-supplied names, useful for query-by-name tests. */
    public static Booking bookingFor(String firstname, String lastname) {
        LocalDate checkin = LocalDate.now().plusDays(2);
        LocalDate checkout = checkin.plusDays(3);
        return Booking.builder()
                .firstname(firstname)
                .lastname(lastname)
                .totalprice(250)
                .depositpaid(false)
                .bookingdates(checkin.format(ISO), checkout.format(ISO))
                .additionalneeds("Late checkout")
                .build();
    }

    public static String uniqueFirstName() {
        return "Auto" + Long.toHexString(ThreadLocalRandom.current().nextLong()).substring(0, 8);
    }

    public static String today() {
        return LocalDate.now().format(ISO);
    }
}
