package smartlib.modern;

import org.junit.jupiter.api.Test;
import smartlib.domain.Book;
import smartlib.domain.BorrowingPolicy;
import smartlib.domain.Member;
import smartlib.domain.MembershipType;
import smartlib.domain.NotificationChannel;
import smartlib.domain.PremiumPolicy;
import smartlib.domain.StandardPolicy;
import smartlib.domain.StudentPolicy;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ModernJavaExamplesTest {

    @Test
    void describeShouldUsePatternMatchingForBook() {
        ModernJavaExamples examples = new ModernJavaExamples();

        Book book = new Book(
                "ISBN001",
                "Modern Java Programming",
                "Joshua Bloch",
                "Programming",
                2018,
                2,
                2
        );

        String result = examples.describe(book);

        assertEquals("Book: Modern Java Programming by Joshua Bloch", result);
    }

    @Test
    void describeShouldUsePatternMatchingForMember() {
        ModernJavaExamples examples = new ModernJavaExamples();

        Member member = new Member(
                "M001",
                "Sahr Mbayo",
                "mbayo262@gmail.com",
                "075088079",
                MembershipType.STANDARD,
                LocalDate.now(),
                NotificationChannel.EMAIL
        );

        String result = examples.describe(member);

        assertEquals("Member: Sahr Mbayo (STANDARD)", result);
    }

    @Test
    void buildNotificationPayloadShouldContainMemberDetails() {
        ModernJavaExamples examples = new ModernJavaExamples();

        Member member = new Member(
                "M001",
                "Sahr Mbayo",
                "mbayo262@gmail.com",
                "075088079",
                MembershipType.STANDARD,
                LocalDate.now(),
                NotificationChannel.EMAIL
        );

        String payload = examples.buildNotificationPayload(
                member,
                "Your book is due soon."
        );

        assertTrue(payload.contains("\"recipientId\": \"M001\""));
        assertTrue(payload.contains("\"recipientName\": \"Sahr Mbayo\""));
        assertTrue(payload.contains("\"recipientEmail\": \"mbayo262@gmail.com\""));
        assertTrue(payload.contains("\"recipientPhone\": \"075088079\""));
        assertTrue(payload.contains("\"message\": \"Your book is due soon.\""));
    }

    @Test
    void selectPolicyShouldReturnCorrectPolicyUsingSwitchExpression() {
        ModernJavaExamples examples = new ModernJavaExamples();

        BorrowingPolicy standard = examples.selectPolicy(MembershipType.STANDARD);
        BorrowingPolicy premium = examples.selectPolicy(MembershipType.PREMIUM);
        BorrowingPolicy student = examples.selectPolicy(MembershipType.STUDENT);

        assertInstanceOf(StandardPolicy.class, standard);
        assertInstanceOf(PremiumPolicy.class, premium);
        assertInstanceOf(StudentPolicy.class, student);
    }
}