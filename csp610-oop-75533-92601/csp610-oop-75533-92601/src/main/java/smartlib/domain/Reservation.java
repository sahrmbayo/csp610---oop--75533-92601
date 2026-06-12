package smartlib.domain;

import java.time.LocalDate;
import java.util.Objects;

public class Reservation {

    private final String reservationID;
    private final Book book;
    private final Member member;
    private final LocalDate reservationDate;
    private final LocalDate expiryDate;
    private ReservationStatus status;

    public Reservation(String reservationID, Book book, Member member,
                       LocalDate reservationDate) {

        this.reservationID = Objects.requireNonNull(reservationID);
        this.book = Objects.requireNonNull(book);
        this.member = Objects.requireNonNull(member);
        this.reservationDate = Objects.requireNonNull(reservationDate);

        // Business rule: reservation expires after 3 days
        this.expiryDate = reservationDate.plusDays(3);
        this.status = ReservationStatus.ACTIVE;
    }

    public String reservationID() {
        return reservationID;
    }

    public Book book() {
        return book;
    }

    public Member member() {
        return member;
    }

    public LocalDate reservationDate() {
        return reservationDate;
    }

    public LocalDate expiryDate() {
        return expiryDate;
    }

    public ReservationStatus status() {
        return status;
    }

    public boolean isExpired(LocalDate today) {
        return status == ReservationStatus.ACTIVE && today.isAfter(expiryDate);
    }

    public void markExpired() {
        this.status = ReservationStatus.EXPIRED;
    }

    public void markCollected() {
        this.status = ReservationStatus.COLLECTED;
    }

    public void cancel() {
        this.status = ReservationStatus.CANCELLED;
    }
}