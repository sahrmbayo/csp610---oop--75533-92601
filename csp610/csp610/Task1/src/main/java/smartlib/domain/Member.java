package smartlib.domain;

import java.time.LocalDate;
import java.util.Objects;

public class Member implements Notifiable {
    private final String memberID;
    private final String name;
    private String email;
    private String phone;
    private MembershipType membershipType;
    private LocalDate joinDate;

    public Member(String memberID, String name, MembershipType membershipType) {
        this.memberID = Objects.requireNonNull(memberID);
        this.name = Objects.requireNonNull(name);
        this.membershipType = Objects.requireNonNull(membershipType);
        this.email = email;
        this.phone = phone;
        this.joinDate = joinDate != null ? joinDate : LocalDate.now();
    }

    public String getMemberID() { return memberID; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public MembershipType getMembershipType() { return membershipType; }
    public LocalDate getJoinDate() { return joinDate; }

    @Override
    public String getContactAddress() { return email; }

    @Override
    public NotificationChannel preferredChannel() {
        return switch (membershipType) {
            case PREMIUM -> NotificationChannel.EMAIL;
            case STUDENT -> NotificationChannel.PUSH;
            case STANDARD -> NotificationChannel.SMS;
        };
    }

    @Override
    public String toString() {
        return String.format("Member[id=%s, name=%s, type=%s]",
                memberID, name, membershipType);
    }
}
