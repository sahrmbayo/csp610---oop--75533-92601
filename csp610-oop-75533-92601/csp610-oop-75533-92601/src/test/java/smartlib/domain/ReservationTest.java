package smartlib.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ReservationTest {

    @Test
    void reservationShouldExpireAfterThreeDays() {
        Member member = new Member(
                "M001",
                "Sahr Mbayo",
                "sahr@example.com",
                "077000000",
                MembershipType.STANDARD,
                LocalDate.now(),
                NotificationChannel.EMAIL
        );

        Book book = new Book(
                "ISBN001",
                "Object-Oriented Programming",
                "A. J. Fofanah",
                "Computer Science",
                2026,
                2,
                0
        );

        LocalDate reservationDate = LocalDate.of(2026, 5, 1);

        Reservation reservation = new Reservation(
                "R001",
                book,
                member,
                reservationDate
        );

        assertEquals(LocalDate.of(2026, 5, 4), reservation.expiryDate());

        LocalDate afterExpiryDate = LocalDate.of(2026, 5, 5);

        assertTrue(reservation.isExpired(afterExpiryDate));
    }

    @Test
    void reservationShouldNotExpireBeforeThreeDays() {
        Member member = new Member(
                "M002",
                "Aminata Kamara",
                "aminata@example.com",
                "076000000",
                MembershipType.STUDENT,
                LocalDate.now(),
                NotificationChannel.SMS
        );

        Book book = new Book(
                "ISBN002",
                "Java Programming",
                "Joshua Bloch",
                "Programming",
                2018,
                1,
                0
        );

        LocalDate reservationDate = LocalDate.of(2026, 5, 1);

        Reservation reservation = new Reservation(
                "R002",
                book,
                member,
                reservationDate
        );

        LocalDate beforeExpiryDate = LocalDate.of(2026, 5, 3);

        assertFalse(reservation.isExpired(beforeExpiryDate));
    }
}