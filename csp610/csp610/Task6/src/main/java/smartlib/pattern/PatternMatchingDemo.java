package smartlib.pattern;

import smartlib.domain.Genre;
import smartlib.domain.LoanStatus;
import smartlib.domain.MembershipType;
import smartlib.domain.NotificationChannel;
import smartlib.domain.records.*;
import smartlib.domain.sealed.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class PatternMatchingDemo {

    public static String classifyEvent(LibraryEvent event) {
        return switch (event) {
            case BookBorrowed e when e.loan().dueDate().isBefore(LocalDate.now().plusDays(3)) ->
                    "URGENT_BORROW: due soon for " + e.member().name();
            case BookBorrowed e ->
                    "BORROW: " + e.member().name() + " borrowed " + e.book().title();
            case BookReturned e when e.fineAmount() > 10.0 ->
                    "HIGH_FINE_RETURN: $%.2f from %s".formatted(e.fineAmount(), e.member().name());
            case BookReturned e when e.hadFine() ->
                    "FINE_RETURN: small fine $%.2f".formatted(e.fineAmount());
            case BookReturned e ->
                    "CLEAN_RETURN: " + e.member().name() + " returned " + e.book().title();
            case BookReserved e ->
                    "RESERVED: " + e.book().title() + " expires " + e.expiryDate();
            case ReservationExpired e ->
                    "RESERVATION_EXPIRED: " + e.reservationId();
            case FineIssued e ->
                    "FINE_ISSUED: $%.2f to %s".formatted(e.fine().amount(), e.member().name());
            case FinePaid e ->
                    "FINE_PAID: $%.2f by %s".formatted(e.fine().amount(), e.member().name());
        };
    }

    public static String inspectObject(Object obj) {
        return switch (obj) {
            case BookRecord b when b.isAvailable() ->
                    "Available book: '%s' by %s (%d copies left)".formatted(b.title(), b.author(), b.availableCopies());
            case BookRecord b ->
                    "Unavailable book: '%s' by %s".formatted(b.title(), b.author());
            case MemberRecord m when m.membershipType() == MembershipType.PREMIUM ->
                    "Premium member: %s (limit: %d books)".formatted(m.name(), m.maxBorrowLimit());
            case MemberRecord m ->
                    "Member: %s [%s]".formatted(m.name(), m.membershipType());
            case LoanRecord l when l.isOverdue() ->
                    "Overdue loan: %s (%d days late)".formatted(l.loanId(), l.overdueDays());
            case LoanRecord l ->
                    "Active loan: %s due %s".formatted(l.loanId(), l.dueDate());
            case FineRecord f when f.isPaid() ->
                    "Paid fine: $%.2f for loan %s".formatted(f.amount(), f.loan().loanId());
            case FineRecord f ->
                    "Unpaid fine: $%.2f — %s".formatted(f.amount(), f.reason());
            case NotificationRecord n ->
                    "Notification via %s to %s: %s".formatted(n.channel(), n.member().name(), n.message());
            case String s when s.isBlank() ->
                    "Empty string";
            case String s ->
                    "String value: " + s;
            case Integer i when i < 0 ->
                    "Negative integer: " + i;
            case Integer i ->
                    "Non-negative integer: " + i;
            case null ->
                    "Null value received";
            default ->
                    "Unknown type: " + obj.getClass().getSimpleName();
        };
    }

    public static String describeMembership(MembershipType type) {
        return switch (type) {
            case STANDARD -> "Standard: up to 3 books, 14-day loan";
            case PREMIUM -> "Premium: up to 10 books, 28-day loan";
            case STUDENT -> "Student: up to 5 books, 21-day loan";
        };
    }

    public static String describeChannel(NotificationChannel channel) {
        return switch (channel) {
            case EMAIL -> "Email notification (standard delivery)";
            case SMS -> "SMS notification (instant)";
            case PUSH -> "Push notification (app-based)";
        };
    }
}
