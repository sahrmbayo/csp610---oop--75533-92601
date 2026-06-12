package smartlib.modern;

import smartlib.domain.Book;
import smartlib.domain.BorrowingPolicy;
import smartlib.domain.Fine;
import smartlib.domain.Loan;
import smartlib.domain.Member;
import smartlib.domain.MembershipType;
import smartlib.domain.Notification;
import smartlib.domain.PremiumPolicy;
import smartlib.domain.Reservation;
import smartlib.domain.StandardPolicy;
import smartlib.domain.StudentPolicy;

import java.time.Instant;

public class ModernJavaExamples {

    /**
     * Demonstrates pattern matching with instanceof.
     */
    public String describe(Object entity) {
        if (entity instanceof Book book) {
            return "Book: " + book.title() + " by " + book.author();
        }

        if (entity instanceof Member member) {
            return "Member: " + member.name() + " (" + member.membershipType() + ")";
        }

        if (entity instanceof Loan loan) {
            return "Loan: " + loan.loanID() + " due " + loan.dueDate();
        }

        if (entity instanceof Reservation reservation) {
            return "Reservation: " + reservation.reservationID()
                    + " expires " + reservation.expiryDate();
        }

        if (entity instanceof Fine fine) {
            return "Fine: $" + fine.amount() + " for " + fine.reason();
        }

        if (entity instanceof Notification notification) {
            return "Notification: " + notification.message()
                    + " via " + notification.channel();
        }

        return String.valueOf(entity);
    }

    /**
     * Demonstrates Java text blocks.
     */
    public String buildNotificationPayload(Member member, String message) {
        return """
                {
                  "recipientId": "%s",
                  "recipientName": "%s",
                  "recipientEmail": "%s",
                  "recipientPhone": "%s",
                  "channel": "%s",
                  "message": "%s",
                  "timestamp": "%s"
                }
                """.formatted(
                member.memberID(),
                member.name(),
                member.email(),
                member.phone(),
                member.preferredChannel(),
                message,
                Instant.now()
        );
    }

    /**
     * Demonstrates switch expression.
     */
    public BorrowingPolicy selectPolicy(MembershipType membershipType) {
        return switch (membershipType) {
            case STANDARD -> new StandardPolicy();
            case PREMIUM -> new PremiumPolicy();
            case STUDENT -> new StudentPolicy();
        };
    }
}