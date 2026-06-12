package smartlib.report;

import java.util.List;

public class CsvReportGenerator implements ReportGenerator {
    @Override
    public void generate(List<?> data) {
        System.out.println("[CSV Report] Generating CSV...");
        data.forEach(item -> System.out.println(item.toString().replace(",", ";")));
    }
}