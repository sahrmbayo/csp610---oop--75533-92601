package smartlib.service;

import smartlib.domain.sealed.*;
import smartlib.domain.records.FineRecord;
import smartlib.domain.records.LoanRecord;
import smartlib.domain.records.MemberRecord;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class EventProcessor {

    private final List<LibraryEvent> eventLog = new ArrayList<>();

    public void process(LibraryEvent event) {
        eventLog.add(event);
        String summary = describe(event);
        System.out.println("[EVENT] " + summary);
    }

    public String describe(LibraryEvent event) {
        return switch (event) {
            case BookBorrowed e -> "[BORROW]  " + e.description();
            case BookReturned e when e.hadFine() -> "[RETURN]  " + e.description() + " ⚠ Fine applied.";
            case BookReturned e -> "[RETURN]  " + e.description();
            case BookReserved e -> "[RESERVE] " + e.description();
            case ReservationExpired e -> "[EXPIRED] " + e.description();
            case FineIssued e -> "[FINE]    " + e.description();
            case FinePaid e -> "[PAID]    " + e.description();
        };
    }

    public double totalFinesIssuedTo(MemberRecord member) {
        return eventLog.stream()
                .filter(e -> e instanceof FineIssued fi && fi.member().memberId().equals(member.memberId()))
                .map(e -> (FineIssued) e)
                .mapToDouble(e -> e.fine().amount())
                .sum();
    }

    public double totalFinesPaidBy(MemberRecord member) {
        return eventLog.stream()
                .filter(e -> e instanceof FinePaid fp && fp.member().memberId().equals(member.memberId()))
                .map(e -> (FinePaid) e)
                .mapToDouble(e -> e.fine().amount())
                .sum();
    }

    public List<LoanRecord> activeLoansByMember(MemberRecord member) {
        return eventLog.stream()
                .filter(e -> e instanceof BookBorrowed bb && bb.member().memberId().equals(member.memberId()))
                .map(e -> ((BookBorrowed) e).loan())
                .filter(loan -> !eventLog.stream()
                        .filter(e -> e instanceof BookReturned)
                        .map(e -> (BookReturned) e)
                        .anyMatch(br -> br.loan().loanId().equals(loan.loanId())))
                .toList();
    }

    public Map<String, Long> eventCountByType() {
        return eventLog.stream()
                .collect(Collectors.groupingBy(
                        e -> e.getClass().getSimpleName(),
                        Collectors.counting()
                ));
    }

    public List<LibraryEvent> getEventLog() {
        return Collections.unmodifiableList(eventLog);
    }
}
