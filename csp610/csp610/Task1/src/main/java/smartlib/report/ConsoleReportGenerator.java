package smartlib.report;

import java.util.List;

public class ConsoleReportGenerator implements ReportGenerator {
    @Override
    public void generate(List<?> data) {
        System.out.println("=== Console Report ===");
        data.forEach(System.out::println);
    }
}