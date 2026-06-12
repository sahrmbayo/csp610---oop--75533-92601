package smartlib.refactor;

import smartlib.domain.Member;

/**
 * Abstraction for sending notifications to members.
 */
public interface NotificationSender {
    void send(Member member, String message);
}