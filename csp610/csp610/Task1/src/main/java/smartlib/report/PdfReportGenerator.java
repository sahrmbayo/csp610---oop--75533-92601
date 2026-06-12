package smartlib.report;

import java.util.List;

public class PdfReportGenerator implements ReportGenerator {
    @Override
    public void generate(List<?> data) {
        System.out.println("[PDF Report] Generating PDF...");
        data.forEach(item -> System.out.println("  " + item));
    }
}