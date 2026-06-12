package smartlib.patterns.structural;

import org.junit.jupiter.api.Test;
import smartlib.domain.Member;
import smartlib.domain.MembershipType;
import smartlib.domain.NotificationChannel;

import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class NotificationDecoratorTest {

    @Test
    void loggingDecoratorShouldDelegateToWrappedService() {
        AtomicInteger sendCount = new AtomicInteger(0);

        NotificationService fakeService = (recipient, message) -> {
            sendCount.incrementAndGet();
        };

        NotificationService service = new LoggingDecorator(fakeService);

        Member member = new Member(
                "M001",
                "Sahr Mbayo",
                "sahr@example.com",
                "077000000",
                MembershipType.STANDARD,
                LocalDate.now(),
                NotificationChannel.EMAIL
        );

        service.send(member, "Your book is due soon.");

        assertEquals(1, sendCount.get());
    }

    @Test
    void retryDecoratorShouldRetryWhenSendingFails() {
        AtomicInteger attempts = new AtomicInteger(0);

        NotificationService unstableService = (recipient, message) -> {
            if (attempts.incrementAndGet() < 3) {
                throw new RuntimeException("Temporary failure");
            }
        };

        NotificationService service = new RetryDecorator(unstableService, 3);

        Member member = new Member(
                "M002",
                "Aminata Kamara",
                "aminata@example.com",
                "076000000",
                MembershipType.STUDENT,
                LocalDate.now(),
                NotificationChannel.SMS
        );

        service.send(member, "Reservation expired.");

        assertEquals(3, attempts.get());
    }

    @Test
    void rateLimitingDecoratorShouldDropExcessNotifications() {
        AtomicInteger sendCount = new AtomicInteger(0);

        NotificationService fakeService = (recipient, message) -> {
            sendCount.incrementAndGet();
        };

        NotificationService service = new RateLimitingDecorator(fakeService, 2);

        Member member = new Member(
                "M003",
                "Mohamed Conteh",
                "mohamed@example.com",
                "088000000",
                MembershipType.PREMIUM,
                LocalDate.now(),
                NotificationChannel.EMAIL
        );

        service.send(member, "Message 1");
        service.send(member, "Message 2");
        service.send(member, "Message 3");

        assertEquals(2, sendCount.get());
    }

    @Test
    void decoratorsCanBeComposedTogether() {
        NotificationService service =
                new RateLimitingDecorator(
                        new RetryDecorator(
                                new LoggingDecorator(
                                        new EmailNotificationService()
                                ),
                                3
                        ),
                        5
                );

        Member member = new Member(
                "M004",
                "Fatmata Bangura",
                "fatmata@example.com",
                "099000000",
                MembershipType.STUDENT,
                LocalDate.now(),
                NotificationChannel.EMAIL
        );

        assertDoesNotThrow(() -> {
            service.send(member, "Your notification was sent successfully.");
        });
    }
}