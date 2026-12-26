package com.iamshaibaz.api.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Wrapper returned by {@code POST /booking}:
 * {@code { "bookingid": 1, "booking": { ... } }}.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class BookingResponse {

    private Integer bookingid;
    private Booking booking;

    public Integer getBookingid() {
        return bookingid;
    }

    public void setBookingid(Integer bookingid) {
        this.bookingid = bookingid;
    }

    public Booking getBooking() {
        return booking;
    }

    public void setBooking(Booking booking) {
        this.booking = booking;
    }
}
