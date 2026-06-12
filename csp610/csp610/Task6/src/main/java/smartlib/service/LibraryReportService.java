package smartlib.service;

import smartlib.domain.records.BookRecord;
import smartlib.domain.records.FineRecord;
import smartlib.domain.records.LoanRecord;
import smartlib.domain.records.MemberRecord;
import smartlib.domain.sealed.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class LibraryReportService {

    private final EventProcessor processor;

    public LibraryReportService(EventProcessor processor) {
        this.processor = processor;
    }

    public String generateSummaryReport() {
        Map<String, Long> counts = processor.eventCountByType();
        StringBuilder sb = new StringBuilder();
        sb.append("=== SmartLib Event Summary Report ===\n");
        sb.append("Generated at: ").append(LocalDateTime.now()).append("\n");
        sb.append("------------------------------------\n");
        counts.forEach((type, count) ->
                sb.append("  %-25s : %d%n".formatted(type, count))
        );
        sb.append("------------------------------------\n");
        sb.append("Total Events: ").append(processor.getEventLog().size()).append("\n");
        return sb.toString();
    }

    public String generateMemberReport(MemberRecord member) {
        double issued = processor.totalFinesIssuedTo(member);
        double paid = processor.totalFinesPaidBy(member);
        List<LoanRecord> activeLoans = processor.activeLoansByMember(member);

        return """
                === Member Report ===
                Name         : %s
                ID           : %s
                Membership   : %s
                Active Loans : %d
                Fines Issued : $%.2f
                Fines Paid   : $%.2f
                Outstanding  : $%.2f
                ====================""".formatted(
                member.name(),
                member.memberId(),
                member.membershipType(),
                activeLoans.size(),
                issued,
                paid,
                issued - paid
        );
    }
}
