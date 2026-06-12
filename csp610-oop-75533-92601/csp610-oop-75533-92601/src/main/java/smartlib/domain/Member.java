package smartlib.domain;

import java.time.LocalDate;
import java.util.Objects;

public class Member implements Notifiable {

    private final String memberID;
    private final String name;
    private final String email;
    private final String phone;
    private final MembershipType membershipType;
    private final LocalDate joinDate;
    private final NotificationChannel preferredChannel;
    private double outstandingFine;

    public Member(String memberID, String name, String email, String phone,
                  MembershipType membershipType, LocalDate joinDate,
                  NotificationChannel preferredChannel) {

        this.memberID = Objects.requireNonNull(memberID);
        this.name = Objects.requireNonNull(name);
        this.email = Objects.requireNonNull(email);
        this.phone = Objects.requireNonNull(phone);
        this.membershipType = Objects.requireNonNull(membershipType);
        this.joinDate = Objects.requireNonNull(joinDate);
        this.preferredChannel = Objects.requireNonNull(preferredChannel);
        this.outstandingFine = 0.0;
    }

    public String memberID() {
        return memberID;
    }

    public String name() {
        return name;
    }

    public String email() {
        return email;
    }

    public String phone() {
        return phone;
    }

    public MembershipType membershipType() {
        return membershipType;
    }

    public LocalDate joinDate() {
        return joinDate;
    }

    public double outstandingFine() {
        return outstandingFine;
    }

    public void addFine(double amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Fine amount cannot be negative");
        }
        outstandingFine += amount;
    }

    public void payFine(double amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Payment amount cannot be negative");
        }

        outstandingFine -= amount;

        if (outstandingFine < 0) {
            outstandingFine = 0;
        }
    }

    @Override
    public String getContactAddress() {
        if (preferredChannel == NotificationChannel.SMS) {
            return phone;
        }
        return email;
    }

    @Override
    public NotificationChannel preferredChannel() {
        return preferredChannel;
    }
}