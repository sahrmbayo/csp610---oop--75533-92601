package smartlib.domain;

import java.time.LocalDate;
import java.util.UUID;

public class Reservation {
    private final String reservationID;
    private final Book book;
    private final Member member;
    private final LocalDate reservationDate;
    private final LocalDate expiryDate;
    private ReservationStatus status;

    public Reservation(Book book, Member member, LocalDate reservationDate) {
        this.reservationID = UUID.randomUUID().toString();
        this.book = book;
        this.member = member;
        this.reservationDate = reservationDate;
        this.expiryDate = reservationDate.plusDays(3);
        this.status = ReservationStatus.PENDING;
    }

    public String getReservationID() { return reservationID; }
    public Book getBook() { return book; }
    public Member getMember() { return member; }
    public LocalDate getReservationDate() { return reservationDate; }
    public LocalDate getExpiryDate() { return expiryDate; }
    public ReservationStatus getStatus() { return status; }

    public void setStatus(ReservationStatus status) { this.status = status; }

    public boolean isExpired() {
        return LocalDate.now().isAfter(expiryDate) && status == ReservationStatus.PENDING;
    }
}