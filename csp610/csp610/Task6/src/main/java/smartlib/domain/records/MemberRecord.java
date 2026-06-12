package smartlib.domain.records;

import smartlib.domain.MembershipType;
import smartlib.domain.NotificationChannel;

import java.time.LocalDate;
import java.util.Objects;

public record MemberRecord(
        String memberId,
        String name,
        String email,
        String phone,
        MembershipType membershipType,
        LocalDate joinDate
) {
    public MemberRecord {
        Objects.requireNonNull(memberId, "Member ID must not be null");
        Objects.requireNonNull(name, "Name must not be null");
        Objects.requireNonNull(email, "Email must not be null");
        Objects.requireNonNull(membershipType, "Membership type must not be null");
        Objects.requireNonNull(joinDate, "Join date must not be null");
        if (!email.contains("@")) throw new IllegalArgumentException("Invalid email address: " + email);
    }

    public String getContactAddress() {
        return email;
    }

    public NotificationChannel preferredChannel() {
        return switch (membershipType) {
            case PREMIUM -> NotificationChannel.PUSH;
            case STANDARD -> NotificationChannel.EMAIL;
            case STUDENT -> NotificationChannel.SMS;
        };
    }

    public int maxBorrowLimit() {
        return membershipType.getMaxBorrowLimit();
    }

    public int loanDurationDays() {
        return membershipType.getLoanDurationDays();
    }
}
