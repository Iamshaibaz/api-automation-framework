package com.iamshaibaz.api.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.Objects;

/**
 * A Restful Booker booking payload.
 *
 * <p>Uses a small fluent builder so tests can express intent compactly, e.g.
 * <pre>{@code
 *   Booking.builder().firstname("Jane").lastname("Doe").build();
 * }</pre>
 *
 * {@code @JsonInclude(NON_NULL)} lets the same class serialize partial (PATCH)
 * payloads — only the fields you set are sent on the wire.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class Booking {

    private String firstname;
    private String lastname;
    private Integer totalprice;
    private Boolean depositpaid;
    private BookingDates bookingdates;
    private String additionalneeds;

    public Booking() {
    }

    public static Builder builder() {
        return new Builder();
    }

    public String getFirstname() {
        return firstname;
    }

    public void setFirstname(String firstname) {
        this.firstname = firstname;
    }

    public String getLastname() {
        return lastname;
    }

    public void setLastname(String lastname) {
        this.lastname = lastname;
    }

    public Integer getTotalprice() {
        return totalprice;
    }

    public void setTotalprice(Integer totalprice) {
        this.totalprice = totalprice;
    }

    public Boolean getDepositpaid() {
        return depositpaid;
    }

    public void setDepositpaid(Boolean depositpaid) {
        this.depositpaid = depositpaid;
    }

    public BookingDates getBookingdates() {
        return bookingdates;
    }

    public void setBookingdates(BookingDates bookingdates) {
        this.bookingdates = bookingdates;
    }

    public String getAdditionalneeds() {
        return additionalneeds;
    }

    public void setAdditionalneeds(String additionalneeds) {
        this.additionalneeds = additionalneeds;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Booking that)) return false;
        return Objects.equals(firstname, that.firstname)
                && Objects.equals(lastname, that.lastname)
                && Objects.equals(totalprice, that.totalprice)
                && Objects.equals(depositpaid, that.depositpaid)
                && Objects.equals(bookingdates, that.bookingdates)
                && Objects.equals(additionalneeds, that.additionalneeds);
    }

    @Override
    public int hashCode() {
        return Objects.hash(firstname, lastname, totalprice, depositpaid, bookingdates, additionalneeds);
    }

    @Override
    public String toString() {
        return "Booking{firstname='" + firstname + "', lastname='" + lastname
                + "', totalprice=" + totalprice + ", depositpaid=" + depositpaid
                + ", bookingdates=" + bookingdates + ", additionalneeds='" + additionalneeds + "'}";
    }

    /** Fluent builder — keeps test data construction readable. */
    public static final class Builder {
        private final Booking b = new Booking();

        public Builder firstname(String v) {
            b.firstname = v;
            return this;
        }

        public Builder lastname(String v) {
            b.lastname = v;
            return this;
        }

        public Builder totalprice(Integer v) {
            b.totalprice = v;
            return this;
        }

        public Builder depositpaid(Boolean v) {
            b.depositpaid = v;
            return this;
        }

        public Builder bookingdates(BookingDates v) {
            b.bookingdates = v;
            return this;
        }

        public Builder bookingdates(String checkin, String checkout) {
            b.bookingdates = new BookingDates(checkin, checkout);
            return this;
        }

        public Builder additionalneeds(String v) {
            b.additionalneeds = v;
            return this;
        }

        public Booking build() {
            return b;
        }
    }
}
